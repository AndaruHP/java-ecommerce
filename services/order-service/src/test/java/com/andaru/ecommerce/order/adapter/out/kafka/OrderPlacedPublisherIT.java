package com.andaru.ecommerce.order.adapter.out.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

import com.andaru.ecommerce.order.application.OrderService;
import com.andaru.ecommerce.order.application.port.CartClient;
import com.andaru.ecommerce.order.application.port.InventoryClient;
import com.andaru.ecommerce.order.application.port.PaymentClient;
import com.andaru.ecommerce.order.application.port.ShippingClient;
import io.micrometer.tracing.Tracer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
		"inventory.oauth2=false",
		"spring.task.scheduling.enabled=false",
		"outbox.poller.enabled=true",
		"outbox.poll-delay-ms=3600000",
		"schema.registry.url=memory"
})
class OrderPlacedPublisherIT {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

	@Container
	@ServiceConnection
	static KafkaContainer kafka = new KafkaContainer("apache/kafka:4.1.0");

	@Autowired
	OrderService orders;

	@Autowired
	OutboxPoller poller;

	@Autowired
	JdbcTemplate jdbc;

	@Autowired
	Tracer tracer;

	@Autowired
	OrderPlacedAvro avro;

	@MockitoBean
	InventoryClient inventory;

	@MockitoBean
	CartClient carts;

	@MockitoBean
	PaymentClient payments;

	@MockitoBean
	ShippingClient shipping;

	@MockitoBean
	JwtDecoder jwtDecoder;

	@Test
	void placeWritesOutboxThenPollerPublishes() {
		var span = tracer.nextSpan().name("test-place").start();
		try (var ignored = tracer.withSpan(span)) {
			when(carts.get()).thenReturn(new CartClient.Snapshot(List.of(new CartClient.Snapshot.Item("MUG-RED", 2, "75000.00", "IDR"))));
			when(payments.charge(any(), any(), any(), any()))
					.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "SUCCEEDED"));
			when(shipping.create(any(), any(), anyInt(), any(), any()))
					.thenReturn(new ShippingClient.Result(UUID.randomUUID(), UUID.randomUUID(), "JNE", "CREATED"));
			var placed = orders.place("it-1");
			assertEquals(2, unpublished());
			var storedPayload = jdbc.queryForObject(
					"select payload from outbox where topic = 'order.order.placed.v1'", byte[].class);
			assertNotNull(storedPayload);
			assertEquals(0, storedPayload[0]);
			var storedAvro = avro.decode(storedPayload);
			assertEquals(placed.id(), storedAvro.orderId());
			assertEquals("MUG-RED", storedAvro.sku());
			var confirmedJson = jdbc.queryForObject(
					"select convert_from(payload, 'UTF8') from outbox where topic = 'order.order.confirmed.v1'",
					String.class);
			assertNotNull(confirmedJson);
			assertTrue(confirmedJson.contains(placed.id().toString()));
			var stored = jdbc.queryForObject(
					"select traceparent from outbox where topic = 'order.order.placed.v1'", String.class);
			assertNotNull(stored);
			assertTrue(stored.startsWith("00-"));
			var traceId = stored.split("-")[1];

			try (var consumer = consumer()) {
				consumer.subscribe(List.of(OrderPlacedMessage.TOPIC));
				assertEquals(0, poll(consumer, Duration.ofSeconds(2)).count());

				poller.publishBatch();
				assertEquals(0, unpublished());

				var records = poll(consumer, Duration.ofSeconds(15));
				assertTrue(records.count() >= 1);
				var record = records.iterator().next();
				assertEquals(placed.id().toString(), record.key());
				var decoded = avro.decode(record.value());
				assertEquals(placed.id(), decoded.orderId());
				assertEquals("MUG-RED", decoded.sku());
				var header = record.headers().lastHeader("traceparent");
				assertNotNull(header);
				assertTrue(new String(header.value(), StandardCharsets.UTF_8).contains(traceId));
			}
		} finally {
			span.end();
		}
	}

	private int unpublished() {
		return jdbc.queryForObject("select count(*) from outbox where published_at is null", Integer.class);
	}

	private KafkaConsumer<String, byte[]> consumer() {
		return new KafkaConsumer<>(Map.of(
				ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
				kafka.getBootstrapServers(),
				ConsumerConfig.GROUP_ID_CONFIG,
				"order-placed-it",
				ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
				"earliest",
				ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
				StringDeserializer.class,
				ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
				org.apache.kafka.common.serialization.ByteArrayDeserializer.class));
	}

	private static ConsumerRecords<String, byte[]> poll(KafkaConsumer<String, byte[]> consumer, Duration wait) {
		ConsumerRecords<String, byte[]> records = ConsumerRecords.empty();
		var deadline = System.nanoTime() + wait.toNanos();
		while (System.nanoTime() < deadline) {
			records = consumer.poll(Duration.ofMillis(500));
			if (records.count() > 0) {
				return records;
			}
		}
		return records;
	}
}

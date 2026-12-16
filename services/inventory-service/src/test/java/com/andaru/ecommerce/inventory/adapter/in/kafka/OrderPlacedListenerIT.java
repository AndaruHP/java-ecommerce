package com.andaru.ecommerce.inventory.adapter.in.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.andaru.ecommerce.inventory.application.OrderPlacedHandler;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = "schema.registry.url=memory")
class OrderPlacedListenerIT {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

	@Container
	@ServiceConnection
	static KafkaContainer kafka = new KafkaContainer("apache/kafka:4.1.0");

	@Autowired
	KafkaTemplate<String, byte[]> kafkaTemplate;

	@Autowired
	OrderPlacedAvro avro;

	@Autowired
	OrderPlacedHandler heard;

	@Autowired
	JdbcTemplate jdbc;

	@MockitoBean
	JwtDecoder jwtDecoder;

	@Test
	void listenerRecordsOrderIdOnce() throws Exception {
		var orderId = UUID.fromString("00000000-0000-4000-8000-000000000042");
		var payload = avro.encode(new OrderPlacedMessage(orderId, "MUG-RED", 1));
		kafkaTemplate.send(OrderPlacedListener.TOPIC, orderId.toString(), payload).get();
		kafkaTemplate.send(OrderPlacedListener.TOPIC, orderId.toString(), payload).get();
		var deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
		while (System.nanoTime() < deadline && !heard.heard(orderId)) {
			Thread.sleep(100);
		}
		assertTrue(heard.heard(orderId));
		assertEquals(1, jdbc.queryForObject("select count(*) from inbox where event_id = ?", Integer.class, orderId));
	}

	@Test
	void poisonRetriesThenLandsOnDltWithoutBlockingNextMessage() throws Exception {
		var poisonId = UUID.fromString("00000000-0000-4000-8000-000000000099");
		var okId = UUID.fromString("00000000-0000-4000-8000-000000000100");
		kafkaTemplate
				.send(
						OrderPlacedListener.TOPIC,
						poisonId.toString(),
						avro.encode(new OrderPlacedMessage(poisonId, "POISON", 1)))
				.get();
		kafkaTemplate
				.send(
						OrderPlacedListener.TOPIC,
						okId.toString(),
						avro.encode(new OrderPlacedMessage(okId, "MUG-RED", 1)))
				.get();

		var deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
		while (System.nanoTime() < deadline && !heard.heard(okId)) {
			Thread.sleep(100);
		}
		assertTrue(heard.heard(okId));
		assertEquals(0, jdbc.queryForObject("select count(*) from inbox where event_id = ?", Integer.class, poisonId));

		try (var consumer = new KafkaConsumer<String, byte[]>(Map.of(
				ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
				kafka.getBootstrapServers(),
				ConsumerConfig.GROUP_ID_CONFIG,
				"dlt-it",
				ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
				"earliest",
				ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
				StringDeserializer.class,
				ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
				ByteArrayDeserializer.class))) {
			consumer.subscribe(List.of(OrderPlacedListener.DLT));
			ConsumerRecords<String, byte[]> records = ConsumerRecords.empty();
			var dltDeadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
			while (System.nanoTime() < dltDeadline) {
				records = consumer.poll(Duration.ofMillis(500));
				if (records.count() > 0) {
					break;
				}
			}
			assertTrue(records.count() >= 1);
			assertEquals("POISON", avro.decode(records.iterator().next().value()).sku());
		}
	}
}

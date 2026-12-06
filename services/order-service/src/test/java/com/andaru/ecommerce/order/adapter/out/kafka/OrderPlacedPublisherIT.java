package com.andaru.ecommerce.order.adapter.out.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.andaru.ecommerce.order.application.OrderService;
import com.andaru.ecommerce.order.application.port.InventoryClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = "inventory.oauth2=false")
class OrderPlacedPublisherIT {

	@Container
	@ServiceConnection
	static KafkaContainer kafka = new KafkaContainer("apache/kafka:4.1.0");

	@Autowired
	OrderService orders;

	@MockitoBean
	InventoryClient inventory;

	@MockitoBean
	JwtDecoder jwtDecoder;

	@Test
	void placePublishesJsonToOrderPlacedTopic() {
		var placed = orders.place("MUG-RED", 2);
		// ServiceConnection wires KafkaTemplate; yaml still says localhost:9092.
		try (var consumer = new KafkaConsumer<String, String>(Map.of(
				ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
				kafka.getBootstrapServers(),
				ConsumerConfig.GROUP_ID_CONFIG,
				"order-placed-it",
				ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,
				"earliest",
				ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
				StringDeserializer.class,
				ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
				StringDeserializer.class))) {
			consumer.subscribe(List.of(KafkaOrderEventPublisher.TOPIC));
			org.apache.kafka.clients.consumer.ConsumerRecords<String, String> records = null;
			var deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
			while (System.nanoTime() < deadline) {
				records = consumer.poll(Duration.ofMillis(500));
				if (records.count() > 0) {
					break;
				}
			}
			assertTrue(records != null && records.count() >= 1);
			var record = records.iterator().next();
			assertEquals(placed.id().toString(), record.key());
			assertTrue(record.value().contains(placed.id().toString()));
			assertTrue(record.value().contains("MUG-RED"));
		}
	}
}

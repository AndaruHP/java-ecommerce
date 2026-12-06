package com.andaru.ecommerce.inventory.adapter.in.kafka;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.andaru.ecommerce.inventory.application.OrderPlacedHandler;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers
class OrderPlacedListenerIT {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

	@Container
	@ServiceConnection
	static KafkaContainer kafka = new KafkaContainer("apache/kafka:4.1.0");

	@Autowired
	KafkaTemplate<String, OrderPlacedMessage> kafkaTemplate;

	@Autowired
	OrderPlacedHandler heard;

	@MockitoBean
	JwtDecoder jwtDecoder;

	@Test
	void listenerRecordsOrderId() throws Exception {
		var orderId = UUID.fromString("00000000-0000-4000-8000-000000000042");
		kafkaTemplate
				.send(OrderPlacedListener.TOPIC, orderId.toString(), new OrderPlacedMessage(orderId, "MUG-RED", 1))
				.get();
		var deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
		while (System.nanoTime() < deadline && !heard.heard(orderId)) {
			Thread.sleep(100);
		}
		assertTrue(heard.heard(orderId));
	}
}

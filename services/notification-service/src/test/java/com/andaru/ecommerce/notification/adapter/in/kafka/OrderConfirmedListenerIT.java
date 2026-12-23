package com.andaru.ecommerce.notification.adapter.in.kafka;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import com.andaru.ecommerce.notification.application.port.DeliveryLog;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.json.JsonMapper;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = "management.health.mail.enabled=false")
class OrderConfirmedListenerIT {

	@Container
	@ServiceConnection
	static KafkaContainer kafka = new KafkaContainer("apache/kafka:4.1.0");

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

	@Autowired
	KafkaTemplate<String, byte[]> kafkaTemplate;

	@Autowired
	DeliveryLog deliveries;

	@Autowired
	JsonMapper json;

	@MockitoBean
	JavaMailSender mail;

	@MockitoBean
	JwtDecoder jwtDecoder;

	@Test
	void confirmedJsonSendsMailOnce() throws Exception {
		var orderId = UUID.fromString("00000000-0000-4000-8000-000000000042");
		var payload = json.writeValueAsBytes(
				new OrderConfirmedListener.Confirmed(orderId, "MUG-RED", 2, "SAVE10", "buyer-1", "alice@example.com"));
		kafkaTemplate.send(OrderConfirmedListener.TOPIC, orderId.toString(), payload).get();
		kafkaTemplate.send(OrderConfirmedListener.TOPIC, orderId.toString(), payload).get();

		verify(mail, timeout(15_000).times(1)).send(any(SimpleMailMessage.class));
		var deadline = System.nanoTime() + Duration.ofSeconds(15).toNanos();
		while (System.nanoTime() < deadline && deliveries.findByOrderId(orderId).isEmpty()) {
			Thread.sleep(100);
		}
		assertTrue(deliveries.findByOrderId(orderId).isPresent());
		assertEquals("MUG-RED", deliveries.findByOrderId(orderId).orElseThrow().sku());
	}
}

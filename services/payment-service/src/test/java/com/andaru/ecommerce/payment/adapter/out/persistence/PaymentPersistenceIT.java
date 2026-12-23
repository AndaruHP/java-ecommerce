package com.andaru.ecommerce.payment.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.andaru.ecommerce.payment.application.PaymentService;
import com.andaru.ecommerce.payment.application.port.OrderWebhook;
import com.andaru.ecommerce.payment.domain.Payment;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers
class PaymentPersistenceIT {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

	@MockitoBean
	JwtDecoder jwtDecoder;

	@MockitoBean
	OrderWebhook webhooks;

	@Autowired
	PaymentService payments;

	@Test
	void successfulChargeSurvivesAsASucceededRow() {
		var charged = payments.charge(UUID.randomUUID(), Payment.Outcome.SUCCESS, com.andaru.ecommerce.payment.domain.Money.of("100000.00", "IDR"));
		var loaded = payments.get(charged.id());
		assertEquals(Payment.Status.SUCCEEDED, loaded.status());
		assertEquals("100000.00", loaded.gross().amount().toPlainString());
		assertEquals(1, payments.succeeded().size());
	}
}

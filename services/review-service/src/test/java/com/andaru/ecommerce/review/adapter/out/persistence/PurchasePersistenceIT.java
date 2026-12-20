package com.andaru.ecommerce.review.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.andaru.ecommerce.review.application.ReviewService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(
		properties =
				"spring.autoconfigure.exclude=org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration")
@Testcontainers
class PurchasePersistenceIT {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

	@Container
	@ServiceConnection
	static MongoDBContainer mongo = new MongoDBContainer("mongo:8");

	@MockitoBean
	JwtDecoder jwtDecoder;

	@Autowired
	ReviewService reviews;

	@Test
	void rememberedPurchaseAllowsTheBuyerToReview() {
		var orderId = UUID.randomUUID();
		reviews.rememberPurchase(orderId, "MUG-RED", "buyer-1");
		var created = reviews.create(orderId, "buyer-1", 5, "nice");
		assertEquals("MUG-RED", created.sku());
	}
}

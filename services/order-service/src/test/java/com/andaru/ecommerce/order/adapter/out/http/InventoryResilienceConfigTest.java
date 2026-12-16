package com.andaru.ecommerce.order.adapter.out.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {"inventory.oauth2=false", "spring.task.scheduling.enabled=false", "schema.registry.url=memory"})
class InventoryResilienceConfigTest {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

	@MockitoBean
	JwtDecoder jwtDecoder;

	@Autowired
	RetryRegistry retries;

	@Autowired
	CircuitBreakerRegistry breakers;

	@Test
	void yamlRegistersInventoryRetryAndBreaker() {
		assertEquals(3, retries.retry("inventory").getRetryConfig().getMaxAttempts());
		assertTrue(breakers.getAllCircuitBreakers().stream().anyMatch(cb -> cb.getName().equals("inventory")));
	}
}

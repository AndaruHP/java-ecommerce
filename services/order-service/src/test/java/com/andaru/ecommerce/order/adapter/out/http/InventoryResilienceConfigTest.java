package com.andaru.ecommerce.order.adapter.out.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class InventoryResilienceConfigTest {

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

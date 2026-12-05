package com.andaru.ecommerce.order.adapter.out.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.andaru.ecommerce.order.application.InventoryRejectedException;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;

class InventoryRetryTest {

	private final Retry retry = Retry.of(
			"inventory",
			RetryConfig.custom()
					.maxAttempts(3)
					.waitDuration(Duration.ofMillis(1))
					.retryExceptions(ResourceAccessException.class)
					.ignoreExceptions(InventoryRejectedException.class)
					.build());

	@Test
	void retriesConnectionFailureThenSucceeds() {
		var attempts = new AtomicInteger();
		Retry.decorateRunnable(retry, () -> {
					if (attempts.incrementAndGet() < 3) {
						throw new ResourceAccessException("inventory down");
					}
				})
				.run();
		assertEquals(3, attempts.get());
	}

	@Test
	void doesNotRetryInventoryRejected() {
		var attempts = new AtomicInteger();
		assertThrows(InventoryRejectedException.class, () -> Retry.decorateRunnable(retry, () -> {
					attempts.incrementAndGet();
					throw new InventoryRejectedException("MUG-RED", 409);
				})
				.run());
		assertEquals(1, attempts.get());
	}
}

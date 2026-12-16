package com.andaru.ecommerce.order.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SagaTest {

	private static final Instant T0 = Instant.parse("2026-01-01T00:00:00Z");

	@Test
	void startIsRunningUntilDeadline() {
		var orderId = UUID.randomUUID();
		var saga = Saga.start(orderId, T0, Duration.ofSeconds(10));
		assertEquals(orderId, saga.orderId());
		assertEquals(Saga.Status.RUNNING, saga.status());
		assertEquals(Saga.Step.RESERVED, saga.lastStep());
		assertEquals(T0.plusSeconds(10), saga.deadlineAt());
	}

	@Test
	void completedAndTimedOutChangeStatus() {
		var saga = Saga.start(UUID.randomUUID(), T0, Duration.ofSeconds(10));
		assertEquals(Saga.Status.COMPLETED, saga.completed().status());
		assertEquals(Saga.Step.VOUCHER, saga.voucherReserved().lastStep());
		assertEquals(Saga.Status.RUNNING, saga.voucherReserved().status());
		assertEquals(Saga.Step.SHIPPED, saga.completed().lastStep());
		assertEquals(Saga.Status.TIMED_OUT, saga.timedOut().status());
		assertEquals(Saga.Step.RELEASED, saga.timedOut().lastStep());
	}

	@Test
	void rejectsZeroTimeout() {
		assertThrows(IllegalArgumentException.class, () -> Saga.start(UUID.randomUUID(), T0, Duration.ZERO));
	}
}

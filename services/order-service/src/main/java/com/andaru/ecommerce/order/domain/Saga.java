package com.andaru.ecommerce.order.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Saga {

	public enum Status {
		RUNNING,
		COMPLETED,
		COMPENSATED,
		TIMED_OUT
	}

	public enum Step {
		RESERVED,
		VOUCHER,
		PAID,
		SHIPPED,
		RELEASED
	}

	private final UUID orderId;
	private final Status status;
	private final Step lastStep;
	private final long version;
	private final Instant startedAt;
	private final Instant deadlineAt;

	public Saga(
			UUID orderId, Status status, Step lastStep, long version, Instant startedAt, Instant deadlineAt) {
		this.orderId = Objects.requireNonNull(orderId, "orderId");
		this.status = Objects.requireNonNull(status, "status");
		this.lastStep = Objects.requireNonNull(lastStep, "lastStep");
		if (version < 0) {
			throw new IllegalArgumentException("version must be >= 0");
		}
		this.version = version;
		this.startedAt = Objects.requireNonNull(startedAt, "startedAt");
		this.deadlineAt = Objects.requireNonNull(deadlineAt, "deadlineAt");
	}

	public static Saga start(UUID orderId, Instant now, Duration timeout) {
		Objects.requireNonNull(timeout, "timeout");
		if (timeout.isNegative() || timeout.isZero()) {
			throw new IllegalArgumentException("timeout must be > 0");
		}
		return new Saga(orderId, Status.RUNNING, Step.RESERVED, 0, now, now.plus(timeout));
	}

	public Saga voucherReserved() {
		return new Saga(orderId, Status.RUNNING, Step.VOUCHER, version, startedAt, deadlineAt);
	}

	public Saga completed() {
		return new Saga(orderId, Status.COMPLETED, Step.SHIPPED, version, startedAt, deadlineAt);
	}

	public Saga compensated() {
		return new Saga(orderId, Status.COMPENSATED, Step.RELEASED, version, startedAt, deadlineAt);
	}

	public Saga timedOut() {
		return new Saga(orderId, Status.TIMED_OUT, Step.RELEASED, version, startedAt, deadlineAt);
	}

	public boolean running() {
		return status == Status.RUNNING;
	}

	public UUID orderId() {
		return orderId;
	}

	public Status status() {
		return status;
	}

	public Step lastStep() {
		return lastStep;
	}

	public long version() {
		return version;
	}

	public Instant startedAt() {
		return startedAt;
	}

	public Instant deadlineAt() {
		return deadlineAt;
	}
}

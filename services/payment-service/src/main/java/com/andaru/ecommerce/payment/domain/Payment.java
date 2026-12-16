package com.andaru.ecommerce.payment.domain;

import java.util.Objects;
import java.util.UUID;

public final class Payment {

	public enum Outcome {
		SUCCESS,
		FAILURE,
		DELAY
	}

	public enum Status {
		PENDING,
		SUCCEEDED,
		FAILED
	}

	private final UUID id;
	private final UUID orderId;
	private final Outcome outcome;
	private final Status status;

	public Payment(UUID id, UUID orderId, Outcome outcome, Status status) {
		this.id = Objects.requireNonNull(id, "id");
		this.orderId = Objects.requireNonNull(orderId, "orderId");
		this.outcome = Objects.requireNonNull(outcome, "outcome");
		this.status = Objects.requireNonNull(status, "status");
	}

	public Payment withStatus(Status status) {
		return new Payment(id, orderId, outcome, status);
	}

	public UUID id() {
		return id;
	}

	public UUID orderId() {
		return orderId;
	}

	public Outcome outcome() {
		return outcome;
	}

	public Status status() {
		return status;
	}
}

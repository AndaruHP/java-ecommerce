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

	public static final Money FAKE_GROSS = Money.of("100000.00", "IDR");
	public static final int COMMISSION_PERCENT = 10;

	private final UUID id;
	private final UUID orderId;
	private final Outcome outcome;
	private final Status status;
	private final Money gross;
	private final Money commission;
	private final Money payout;

	public Payment(UUID id, UUID orderId, Outcome outcome, Status status) {
		this(id, orderId, outcome, status, null, null, null);
	}

	public Payment(
			UUID id,
			UUID orderId,
			Outcome outcome,
			Status status,
			Money gross,
			Money commission,
			Money payout) {
		this.id = Objects.requireNonNull(id, "id");
		this.orderId = Objects.requireNonNull(orderId, "orderId");
		this.outcome = Objects.requireNonNull(outcome, "outcome");
		this.status = Objects.requireNonNull(status, "status");
		this.gross = gross;
		this.commission = commission;
		this.payout = payout;
	}

	public Payment withStatus(Status status) {
		return new Payment(id, orderId, outcome, status, gross, commission, payout);
	}

	public Payment withLedger(Money gross, Money commission, Money payout) {
		return new Payment(id, orderId, outcome, status, gross, commission, payout);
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

	public Money gross() {
		return gross;
	}

	public Money commission() {
		return commission;
	}

	public Money payout() {
		return payout;
	}
}

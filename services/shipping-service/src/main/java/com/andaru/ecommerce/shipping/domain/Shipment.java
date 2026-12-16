package com.andaru.ecommerce.shipping.domain;

import java.util.Objects;
import java.util.UUID;

public final class Shipment {

	public enum Outcome {
		SUCCESS,
		FAILURE
	}

	public enum Status {
		CREATED,
		REJECTED
	}

	private final UUID id;
	private final UUID orderId;
	private final String sku;
	private final int quantity;
	private final String courier;
	private final int amount;
	private final String currency;
	private final Status status;

	public Shipment(
			UUID id,
			UUID orderId,
			String sku,
			int quantity,
			String courier,
			int amount,
			String currency,
			Status status) {
		this.id = Objects.requireNonNull(id, "id");
		this.orderId = Objects.requireNonNull(orderId, "orderId");
		if (sku == null || sku.isBlank()) {
			throw new IllegalArgumentException("SKU code must not be blank");
		}
		if (quantity < 1) {
			throw new IllegalArgumentException("quantity must be >= 1");
		}
		if (courier == null || courier.isBlank()) {
			throw new IllegalArgumentException("courier must not be blank");
		}
		if (amount < 0) {
			throw new IllegalArgumentException("amount must be >= 0");
		}
		if (currency == null || currency.isBlank()) {
			throw new IllegalArgumentException("currency must not be blank");
		}
		this.sku = sku.trim();
		this.quantity = quantity;
		this.courier = courier.trim();
		this.amount = amount;
		this.currency = currency.trim();
		this.status = Objects.requireNonNull(status, "status");
	}

	public UUID id() {
		return id;
	}

	public UUID orderId() {
		return orderId;
	}

	public String sku() {
		return sku;
	}

	public int quantity() {
		return quantity;
	}

	public String courier() {
		return courier;
	}

	public int amount() {
		return amount;
	}

	public String currency() {
		return currency;
	}

	public Status status() {
		return status;
	}
}

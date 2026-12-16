package com.andaru.ecommerce.order.domain;

import java.util.Objects;
import java.util.UUID;

public final class Order {

	public enum Status {
		PENDING_PAYMENT,
		PAID,
		FAILED
	}

	private final UUID id;
	private final String sku;
	private final int quantity;
	private final Status status;

	public Order(UUID id, String sku, int quantity) {
		this(id, sku, quantity, Status.PENDING_PAYMENT);
	}

	public Order(UUID id, String sku, int quantity, Status status) {
		this.id = Objects.requireNonNull(id, "id");
		if (sku == null || sku.isBlank()) {
			throw new IllegalArgumentException("SKU code must not be blank");
		}
		if (quantity < 1) {
			throw new IllegalArgumentException("quantity must be >= 1");
		}
		this.sku = sku.trim();
		this.quantity = quantity;
		this.status = Objects.requireNonNull(status, "status");
	}

	public Order paid() {
		return new Order(id, sku, quantity, Status.PAID);
	}

	public Order failed() {
		return new Order(id, sku, quantity, Status.FAILED);
	}

	public UUID id() {
		return id;
	}

	public String sku() {
		return sku;
	}

	public int quantity() {
		return quantity;
	}

	public Status status() {
		return status;
	}
}

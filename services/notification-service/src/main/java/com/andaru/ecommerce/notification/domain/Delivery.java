package com.andaru.ecommerce.notification.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class Delivery {

	private final UUID orderId;
	private final String to;
	private final String sku;
	private final int quantity;
	private final Instant sentAt;

	public Delivery(UUID orderId, String to, String sku, int quantity, Instant sentAt) {
		this.orderId = Objects.requireNonNull(orderId, "orderId");
		if (to == null || to.isBlank()) {
			throw new IllegalArgumentException("to must not be blank");
		}
		if (sku == null || sku.isBlank()) {
			throw new IllegalArgumentException("sku must not be blank");
		}
		if (quantity < 1) {
			throw new IllegalArgumentException("quantity must be >= 1");
		}
		this.to = to.trim();
		this.sku = sku.trim();
		this.quantity = quantity;
		this.sentAt = Objects.requireNonNull(sentAt, "sentAt");
	}

	public UUID orderId() {
		return orderId;
	}

	public String to() {
		return to;
	}

	public String sku() {
		return sku;
	}

	public int quantity() {
		return quantity;
	}

	public Instant sentAt() {
		return sentAt;
	}
}

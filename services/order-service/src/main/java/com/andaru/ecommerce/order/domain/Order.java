package com.andaru.ecommerce.order.domain;

import java.util.Objects;
import java.util.UUID;

public final class Order {

	private final UUID id;
	private final String sku;
	private final int quantity;

	public Order(UUID id, String sku, int quantity) {
		this.id = Objects.requireNonNull(id, "id");
		if (sku == null || sku.isBlank()) {
			throw new IllegalArgumentException("SKU code must not be blank");
		}
		if (quantity < 1) {
			throw new IllegalArgumentException("quantity must be >= 1");
		}
		this.sku = sku.trim();
		this.quantity = quantity;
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
}

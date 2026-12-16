package com.andaru.ecommerce.review.domain;

import java.util.Objects;
import java.util.UUID;

public final class Purchase {

	private final UUID orderId;
	private final String sku;
	private final String buyerId;

	public Purchase(UUID orderId, String sku, String buyerId) {
		this.orderId = Objects.requireNonNull(orderId, "orderId");
		if (sku == null || sku.isBlank()) {
			throw new IllegalArgumentException("SKU code must not be blank");
		}
		if (buyerId == null || buyerId.isBlank()) {
			throw new IllegalArgumentException("buyerId must not be blank");
		}
		this.sku = sku.trim();
		this.buyerId = buyerId.trim();
	}

	public boolean matches(String buyerId) {
		return this.buyerId.equals(buyerId);
	}

	public UUID orderId() {
		return orderId;
	}

	public String sku() {
		return sku;
	}

	public String buyerId() {
		return buyerId;
	}
}

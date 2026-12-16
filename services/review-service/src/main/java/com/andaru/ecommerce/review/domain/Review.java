package com.andaru.ecommerce.review.domain;

import java.util.Objects;
import java.util.UUID;

public final class Review {

	private final UUID id;
	private final UUID orderId;
	private final String sku;
	private final String buyerId;
	private final int rating;
	private final String comment;

	public Review(UUID id, UUID orderId, String sku, String buyerId, int rating, String comment) {
		this.id = Objects.requireNonNull(id, "id");
		this.orderId = Objects.requireNonNull(orderId, "orderId");
		if (sku == null || sku.isBlank()) {
			throw new IllegalArgumentException("SKU code must not be blank");
		}
		if (buyerId == null || buyerId.isBlank()) {
			throw new IllegalArgumentException("buyerId must not be blank");
		}
		if (rating < 1 || rating > 5) {
			throw new IllegalArgumentException("rating must be 1..5");
		}
		this.sku = sku.trim();
		this.buyerId = buyerId.trim();
		this.rating = rating;
		this.comment = comment == null ? "" : comment.trim();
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

	public String buyerId() {
		return buyerId;
	}

	public int rating() {
		return rating;
	}

	public String comment() {
		return comment;
	}
}

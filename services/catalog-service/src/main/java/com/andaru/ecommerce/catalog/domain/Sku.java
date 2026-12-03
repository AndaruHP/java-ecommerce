package com.andaru.ecommerce.catalog.domain;

import java.util.Objects;

public record Sku(String code, Money price) {

	public Sku {
		if (code == null || code.isBlank()) {
			throw new IllegalArgumentException("SKU code must not be blank");
		}
		Objects.requireNonNull(price, "price");
		if (!price.isPositive()) {
			throw new IllegalArgumentException("price must be positive");
		}
		code = code.trim();
	}
}

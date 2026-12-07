package com.andaru.ecommerce.cart.domain;

public record CartItem(String sku, int quantity) {

	public CartItem {
		if (sku == null || sku.isBlank()) {
			throw new IllegalArgumentException("SKU code must not be blank");
		}
		if (quantity < 1) {
			throw new IllegalArgumentException("quantity must be >= 1");
		}
		sku = sku.trim();
	}
}

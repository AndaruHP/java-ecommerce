package com.andaru.ecommerce.cart.domain;

public record CartItem(String sku, int quantity, String unitAmount, String currency) {

	public CartItem(String sku, int quantity) {
		this(sku, quantity, "0.00", "IDR");
	}

	public CartItem {
		if (sku == null || sku.isBlank()) {
			throw new IllegalArgumentException("SKU code must not be blank");
		}
		if (quantity < 1) {
			throw new IllegalArgumentException("quantity must be >= 1");
		}
		if (unitAmount == null || unitAmount.isBlank()) {
			throw new IllegalArgumentException("unitAmount must not be blank");
		}
		if (currency == null || currency.isBlank()) {
			throw new IllegalArgumentException("currency must not be blank");
		}
		sku = sku.trim();
		unitAmount = unitAmount.trim();
		currency = currency.trim().toUpperCase();
	}
}

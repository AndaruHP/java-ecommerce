package com.andaru.ecommerce.inventory.domain;

public final class StockItem {

	private final String sku;
	private int available;

	public StockItem(String sku, int available) {
		if (sku == null || sku.isBlank()) {
			throw new IllegalArgumentException("SKU code must not be blank");
		}
		if (available < 0) {
			throw new IllegalArgumentException("available must be >= 0");
		}
		this.sku = sku.trim();
		this.available = available;
	}

	public void reserve(int quantity) {
		if (quantity < 1) {
			throw new IllegalArgumentException("quantity must be >= 1");
		}
		if (quantity > available) {
			throw new InsufficientStockException(sku, quantity, available);
		}
		available -= quantity;
	}

	public void release(int quantity) {
		if (quantity < 1) {
			throw new IllegalArgumentException("quantity must be >= 1");
		}
		available += quantity;
	}

	public String sku() {
		return sku;
	}

	public int available() {
		return available;
	}
}

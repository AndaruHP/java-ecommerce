package com.andaru.ecommerce.order.application;

public class InventoryRejectedException extends RuntimeException {

	public InventoryRejectedException(String sku, int status) {
		super("inventory rejected reserve for %s (HTTP %d)".formatted(sku, status));
	}
}

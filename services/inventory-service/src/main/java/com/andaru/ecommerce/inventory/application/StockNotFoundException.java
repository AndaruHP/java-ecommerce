package com.andaru.ecommerce.inventory.application;

public class StockNotFoundException extends RuntimeException {

	public StockNotFoundException(String sku) {
		super("stock not found: " + sku);
	}
}

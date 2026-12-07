package com.andaru.ecommerce.cart.application;

public class SkuNotFoundException extends RuntimeException {

	public SkuNotFoundException(String sku) {
		super("sku not found: " + sku);
	}
}

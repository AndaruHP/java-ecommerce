package com.andaru.ecommerce.catalog.application;

import java.util.UUID;

public class ProductNotFoundException extends RuntimeException {

	public ProductNotFoundException(UUID id) {
		super("product not found: " + id);
	}

	public ProductNotFoundException(String sku) {
		super("product not found for sku: " + sku);
	}
}

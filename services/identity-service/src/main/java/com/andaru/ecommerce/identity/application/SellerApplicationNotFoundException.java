package com.andaru.ecommerce.identity.application;

import java.util.UUID;

public class SellerApplicationNotFoundException extends RuntimeException {

	public SellerApplicationNotFoundException(UUID id) {
		super("seller application not found: " + id);
	}
}

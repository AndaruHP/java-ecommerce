package com.andaru.ecommerce.order.application;

import java.util.UUID;

public class OrderNotFoundException extends RuntimeException {

	public OrderNotFoundException(UUID id) {
		super("order not found: " + id);
	}
}

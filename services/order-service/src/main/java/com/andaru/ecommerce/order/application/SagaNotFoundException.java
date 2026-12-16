package com.andaru.ecommerce.order.application;

import java.util.UUID;

public class SagaNotFoundException extends RuntimeException {

	public SagaNotFoundException(UUID orderId) {
		super("saga not found: " + orderId);
	}
}

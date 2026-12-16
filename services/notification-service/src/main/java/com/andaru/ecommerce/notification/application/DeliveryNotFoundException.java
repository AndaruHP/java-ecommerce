package com.andaru.ecommerce.notification.application;

import java.util.UUID;

public class DeliveryNotFoundException extends RuntimeException {

	public DeliveryNotFoundException(UUID orderId) {
		super("delivery not found for order " + orderId);
	}
}

package com.andaru.ecommerce.order.application;

import java.util.UUID;

public class NotificationNotFoundException extends RuntimeException {

	public NotificationNotFoundException(UUID orderId) {
		super("notification not found for order: " + orderId);
	}
}

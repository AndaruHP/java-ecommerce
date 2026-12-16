package com.andaru.ecommerce.order.application;

import java.util.UUID;

public class ShipmentRejectedException extends RuntimeException {

	public ShipmentRejectedException(UUID orderId) {
		super("shipping-service rejected shipment for " + orderId);
	}
}

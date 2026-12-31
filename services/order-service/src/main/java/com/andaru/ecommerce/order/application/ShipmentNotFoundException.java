package com.andaru.ecommerce.order.application;

import java.util.UUID;

public class ShipmentNotFoundException extends RuntimeException {

	public ShipmentNotFoundException(UUID orderId) {
		super("shipment not found for order: " + orderId);
	}
}

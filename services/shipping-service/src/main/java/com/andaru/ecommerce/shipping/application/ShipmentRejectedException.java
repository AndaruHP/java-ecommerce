package com.andaru.ecommerce.shipping.application;

import java.util.UUID;

public class ShipmentRejectedException extends RuntimeException {

	public ShipmentRejectedException(UUID orderId) {
		super("courier rejected shipment for order " + orderId);
	}
}

package com.andaru.ecommerce.shipping.application;

import java.util.UUID;

public class ShipmentNotFoundException extends RuntimeException {

	public ShipmentNotFoundException(UUID id) {
		super("shipment not found: " + id);
	}
}

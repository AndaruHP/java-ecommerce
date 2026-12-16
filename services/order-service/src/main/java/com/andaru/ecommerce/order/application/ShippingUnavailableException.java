package com.andaru.ecommerce.order.application;

public class ShippingUnavailableException extends RuntimeException {

	public ShippingUnavailableException(Throwable cause) {
		super("shipping-service is unavailable", cause);
	}
}

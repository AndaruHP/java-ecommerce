package com.andaru.ecommerce.order.application;

public class PaymentUnavailableException extends RuntimeException {

	public PaymentUnavailableException(Throwable cause) {
		super("payment-service is unavailable", cause);
	}
}

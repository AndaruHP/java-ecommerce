package com.andaru.ecommerce.order.application;

public class PromotionUnavailableException extends RuntimeException {

	public PromotionUnavailableException(Throwable cause) {
		super("promotion-service is unavailable", cause);
	}
}

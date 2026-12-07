package com.andaru.ecommerce.order.application;

public class EmptyCartException extends RuntimeException {

	public EmptyCartException() {
		super("cart is empty");
	}
}

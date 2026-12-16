package com.andaru.ecommerce.order.application;

import java.util.UUID;

public class OrderNotOwnedException extends RuntimeException {

	public OrderNotOwnedException(UUID id) {
		super("order " + id + " is not owned by the caller");
	}
}

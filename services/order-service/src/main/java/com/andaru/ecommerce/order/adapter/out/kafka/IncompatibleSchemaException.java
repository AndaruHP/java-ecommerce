package com.andaru.ecommerce.order.adapter.out.kafka;

class IncompatibleSchemaException extends RuntimeException {

	IncompatibleSchemaException(String message) {
		super(message);
	}
}

package com.andaru.ecommerce.inventory.adapter.in.kafka;

class IncompatibleSchemaException extends RuntimeException {

	IncompatibleSchemaException(String message) {
		super(message);
	}
}

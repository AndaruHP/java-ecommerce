package com.andaru.ecommerce.catalog.application;

import java.util.UUID;

public class ProductForbiddenException extends RuntimeException {

	public ProductForbiddenException(UUID id) {
		super("not the owner of product: " + id);
	}
}

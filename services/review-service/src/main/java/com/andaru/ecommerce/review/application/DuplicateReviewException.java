package com.andaru.ecommerce.review.application;

import java.util.UUID;

public class DuplicateReviewException extends RuntimeException {

	public DuplicateReviewException(UUID orderId) {
		super("review already exists for order " + orderId);
	}
}

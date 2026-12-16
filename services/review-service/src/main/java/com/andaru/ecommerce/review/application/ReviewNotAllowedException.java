package com.andaru.ecommerce.review.application;

public class ReviewNotAllowedException extends RuntimeException {

	public ReviewNotAllowedException(String message) {
		super(message);
	}
}

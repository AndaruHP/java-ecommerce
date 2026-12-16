package com.andaru.ecommerce.review.adapter.in.web;

import com.andaru.ecommerce.review.domain.Review;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

record CreateReviewRequest(@NotNull UUID orderId, @Min(1) @Max(5) int rating, String comment) {}

record ReviewResponse(UUID id, UUID orderId, String sku, String buyerId, int rating, String comment) {

	static ReviewResponse from(Review review) {
		return new ReviewResponse(
				review.id(), review.orderId(), review.sku(), review.buyerId(), review.rating(), review.comment());
	}
}

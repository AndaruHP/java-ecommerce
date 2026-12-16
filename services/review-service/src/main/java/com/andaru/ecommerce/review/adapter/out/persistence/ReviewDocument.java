package com.andaru.ecommerce.review.adapter.out.persistence;

import com.andaru.ecommerce.review.domain.Review;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("reviews")
record ReviewDocument(
		@Id UUID id,
		@Indexed(unique = true) UUID orderId,
		@Indexed String sku,
		String buyerId,
		int rating,
		String comment) {

	static ReviewDocument from(Review review) {
		return new ReviewDocument(
				review.id(), review.orderId(), review.sku(), review.buyerId(), review.rating(), review.comment());
	}

	Review toDomain() {
		return new Review(id, orderId, sku, buyerId, rating, comment);
	}
}

package com.andaru.ecommerce.review.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.andaru.ecommerce.review.domain.Review;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ReviewDocumentTest {

	@Test
	void roundTripsDomain() {
		var review = new Review(
				UUID.fromString("11111111-1111-1111-1111-111111111111"),
				UUID.fromString("22222222-2222-2222-2222-222222222222"),
				"MUG-RED",
				"buyer-1",
				5,
				"nice mug");
		var restored = ReviewDocument.from(review).toDomain();
		assertEquals(review.id(), restored.id());
		assertEquals(review.orderId(), restored.orderId());
		assertEquals("MUG-RED", restored.sku());
		assertEquals(5, restored.rating());
	}
}

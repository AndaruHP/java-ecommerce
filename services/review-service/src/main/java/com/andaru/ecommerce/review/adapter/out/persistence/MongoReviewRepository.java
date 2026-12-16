package com.andaru.ecommerce.review.adapter.out.persistence;

import com.andaru.ecommerce.review.application.port.ReviewRepository;
import com.andaru.ecommerce.review.domain.Review;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class MongoReviewRepository implements ReviewRepository {

	private final SpringDataReviews mongo;

	MongoReviewRepository(SpringDataReviews mongo) {
		this.mongo = mongo;
	}

	@Override
	public Review save(Review review) {
		return mongo.save(ReviewDocument.from(review)).toDomain();
	}

	@Override
	public Optional<Review> findByOrderId(UUID orderId) {
		return mongo.findByOrderId(orderId).map(ReviewDocument::toDomain);
	}

	@Override
	public List<Review> findBySku(String sku) {
		return mongo.findBySku(sku).stream().map(ReviewDocument::toDomain).toList();
	}
}

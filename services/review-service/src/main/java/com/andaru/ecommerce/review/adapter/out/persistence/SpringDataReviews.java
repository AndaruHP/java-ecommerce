package com.andaru.ecommerce.review.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.mongodb.repository.MongoRepository;

interface SpringDataReviews extends MongoRepository<ReviewDocument, UUID> {

	Optional<ReviewDocument> findByOrderId(UUID orderId);

	List<ReviewDocument> findBySku(String sku);
}

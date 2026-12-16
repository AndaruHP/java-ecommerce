package com.andaru.ecommerce.review.application.port;

import com.andaru.ecommerce.review.domain.Review;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReviewRepository {

	Review save(Review review);

	Optional<Review> findByOrderId(UUID orderId);

	List<Review> findBySku(String sku);
}

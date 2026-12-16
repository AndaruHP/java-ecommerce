package com.andaru.ecommerce.review.application;

import com.andaru.ecommerce.review.application.port.PurchaseLog;
import com.andaru.ecommerce.review.application.port.ReviewRepository;
import com.andaru.ecommerce.review.domain.Purchase;
import com.andaru.ecommerce.review.domain.Review;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {

	private final ReviewRepository reviews;
	private final PurchaseLog purchases;

	public ReviewService(ReviewRepository reviews, PurchaseLog purchases) {
		this.reviews = reviews;
		this.purchases = purchases;
	}

	public void rememberPurchase(UUID orderId, String sku, String buyerId) {
		if (buyerId == null || buyerId.isBlank()) {
			return;
		}
		purchases.remember(new Purchase(orderId, sku, buyerId));
	}

	public Review create(UUID orderId, String buyerId, int rating, String comment) {
		var purchase = purchases
				.findByOrderId(orderId)
				.orElseThrow(() -> new ReviewNotAllowedException("order is not a completed purchase"));
		if (!purchase.matches(buyerId)) {
			throw new ReviewNotAllowedException("only the buyer may review this order");
		}
		if (reviews.findByOrderId(orderId).isPresent()) {
			throw new DuplicateReviewException(orderId);
		}
		return reviews.save(new Review(UUID.randomUUID(), orderId, purchase.sku(), buyerId, rating, comment));
	}

	public List<Review> listBySku(String sku) {
		if (sku == null || sku.isBlank()) {
			throw new IllegalArgumentException("sku is required");
		}
		return reviews.findBySku(sku.trim());
	}
}

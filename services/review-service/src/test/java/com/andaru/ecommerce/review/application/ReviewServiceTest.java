package com.andaru.ecommerce.review.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.andaru.ecommerce.review.application.port.PurchaseLog;
import com.andaru.ecommerce.review.application.port.ReviewRepository;
import com.andaru.ecommerce.review.domain.Purchase;
import com.andaru.ecommerce.review.domain.Review;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;

class ReviewServiceTest {

	@Test
	void buyerWithCompletedOrderCanReviewOnce() {
		var reviews = new MapReviews();
		var purchases = new MapPurchases();
		var service = new ReviewService(reviews, purchases);
		var orderId = UUID.randomUUID();
		service.rememberPurchase(orderId, "MUG-RED", "buyer-1");

		var created = service.create(orderId, "buyer-1", 5, "nice mug");
		assertThat(created.sku()).isEqualTo("MUG-RED");
		assertThat(service.listBySku("MUG-RED")).hasSize(1);
		assertThatThrownBy(() -> service.create(orderId, "buyer-1", 4, "again"))
				.isInstanceOf(DuplicateReviewException.class);
	}

	@Test
	void otherBuyerCannotReview() {
		var service = new ReviewService(new MapReviews(), new MapPurchases());
		var orderId = UUID.randomUUID();
		service.rememberPurchase(orderId, "MUG-RED", "buyer-1");
		assertThatThrownBy(() -> service.create(orderId, "buyer-2", 5, "stolen"))
				.isInstanceOf(ReviewNotAllowedException.class);
	}

	@Test
	void incompleteOrderCannotReview() {
		var service = new ReviewService(new MapReviews(), new MapPurchases());
		assertThatThrownBy(() -> service.create(UUID.randomUUID(), "buyer-1", 5, "nope"))
				.isInstanceOf(ReviewNotAllowedException.class);
	}

	static final class MapReviews implements ReviewRepository {

		private final ConcurrentHashMap<UUID, Review> byOrder = new ConcurrentHashMap<>();

		@Override
		public Review save(Review review) {
			byOrder.put(review.orderId(), review);
			return review;
		}

		@Override
		public Optional<Review> findByOrderId(UUID orderId) {
			return Optional.ofNullable(byOrder.get(orderId));
		}

		@Override
		public List<Review> findBySku(String sku) {
			return byOrder.values().stream().filter(review -> review.sku().equals(sku)).toList();
		}
	}

	static final class MapPurchases implements PurchaseLog {

		private final ConcurrentHashMap<UUID, Purchase> byOrder = new ConcurrentHashMap<>();

		@Override
		public void remember(Purchase purchase) {
			byOrder.putIfAbsent(purchase.orderId(), purchase);
		}

		@Override
		public Optional<Purchase> findByOrderId(UUID orderId) {
			return Optional.ofNullable(byOrder.get(orderId));
		}
	}
}

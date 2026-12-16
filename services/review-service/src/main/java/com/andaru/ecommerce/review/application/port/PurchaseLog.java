package com.andaru.ecommerce.review.application.port;

import com.andaru.ecommerce.review.domain.Purchase;
import java.util.Optional;
import java.util.UUID;

public interface PurchaseLog {

	void remember(Purchase purchase);

	Optional<Purchase> findByOrderId(UUID orderId);
}

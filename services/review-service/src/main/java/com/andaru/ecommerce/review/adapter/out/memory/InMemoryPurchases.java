package com.andaru.ecommerce.review.adapter.out.memory;

import com.andaru.ecommerce.review.application.port.PurchaseLog;
import com.andaru.ecommerce.review.domain.Purchase;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
class InMemoryPurchases implements PurchaseLog {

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

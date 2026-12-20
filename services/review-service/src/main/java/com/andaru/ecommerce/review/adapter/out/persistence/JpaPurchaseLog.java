package com.andaru.ecommerce.review.adapter.out.persistence;

import com.andaru.ecommerce.review.application.port.PurchaseLog;
import com.andaru.ecommerce.review.domain.Purchase;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaPurchaseLog implements PurchaseLog {

	private final SpringDataPurchaseRepository spring;

	JpaPurchaseLog(SpringDataPurchaseRepository spring) {
		this.spring = spring;
	}

	@Override
	public void remember(Purchase purchase) {
		if (spring.existsById(purchase.orderId())) {
			return;
		}
		spring.save(PurchaseEntity.from(purchase));
	}

	@Override
	public Optional<Purchase> findByOrderId(UUID orderId) {
		return spring.findById(orderId).map(PurchaseEntity::toDomain);
	}
}

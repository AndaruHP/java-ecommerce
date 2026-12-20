package com.andaru.ecommerce.review.adapter.out.persistence;

import com.andaru.ecommerce.review.domain.Purchase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "purchases")
class PurchaseEntity {

	@Id
	@Column(name = "order_id")
	private UUID orderId;

	@Column(nullable = false, length = 64)
	private String sku;

	@Column(name = "buyer_id", nullable = false, length = 64)
	private String buyerId;

	protected PurchaseEntity() {}

	static PurchaseEntity from(Purchase purchase) {
		var entity = new PurchaseEntity();
		entity.orderId = purchase.orderId();
		entity.sku = purchase.sku();
		entity.buyerId = purchase.buyerId();
		return entity;
	}

	Purchase toDomain() {
		return new Purchase(orderId, sku, buyerId);
	}
}

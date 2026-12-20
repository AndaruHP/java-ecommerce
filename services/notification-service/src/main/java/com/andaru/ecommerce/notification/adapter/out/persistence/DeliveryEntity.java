package com.andaru.ecommerce.notification.adapter.out.persistence;

import com.andaru.ecommerce.notification.domain.Delivery;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "deliveries")
class DeliveryEntity {

	@Id
	@Column(name = "order_id")
	private UUID orderId;

	@Column(nullable = false, length = 200)
	private String recipient;

	@Column(nullable = false, length = 64)
	private String sku;

	@Column(nullable = false)
	private int quantity;

	@Column(name = "sent_at", nullable = false)
	private Instant sentAt;

	protected DeliveryEntity() {}

	static DeliveryEntity from(Delivery delivery) {
		var entity = new DeliveryEntity();
		entity.orderId = delivery.orderId();
		entity.recipient = delivery.to();
		entity.sku = delivery.sku();
		entity.quantity = delivery.quantity();
		entity.sentAt = delivery.sentAt();
		return entity;
	}

	Delivery toDomain() {
		return new Delivery(orderId, recipient, sku, quantity, sentAt);
	}
}

package com.andaru.ecommerce.order.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "idempotency_keys")
class IdempotencyKeyEntity {

	@Id
	@Column(name = "idempotency_key", length = 64)
	private String key;

	@Column(name = "order_id", nullable = false)
	private UUID orderId;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected IdempotencyKeyEntity() {}

	static IdempotencyKeyEntity of(String key, UUID orderId) {
		var entity = new IdempotencyKeyEntity();
		entity.key = key;
		entity.orderId = orderId;
		entity.createdAt = Instant.now();
		return entity;
	}

	UUID orderId() {
		return orderId;
	}
}

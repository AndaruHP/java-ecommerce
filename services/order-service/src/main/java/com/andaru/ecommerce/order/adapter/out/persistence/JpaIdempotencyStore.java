package com.andaru.ecommerce.order.adapter.out.persistence;

import com.andaru.ecommerce.order.application.port.IdempotencyStore;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaIdempotencyStore implements IdempotencyStore {

	private final SpringDataIdempotencyKeyRepository spring;

	JpaIdempotencyStore(SpringDataIdempotencyKeyRepository spring) {
		this.spring = spring;
	}

	@Override
	public Optional<UUID> findOrderId(String key) {
		return spring.findById(key).map(IdempotencyKeyEntity::orderId);
	}

	@Override
	public void remember(String key, UUID orderId) {
		spring.save(IdempotencyKeyEntity.of(key, orderId));
	}
}

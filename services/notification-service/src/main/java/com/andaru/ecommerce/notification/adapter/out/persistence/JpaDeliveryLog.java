package com.andaru.ecommerce.notification.adapter.out.persistence;

import com.andaru.ecommerce.notification.application.port.DeliveryLog;
import com.andaru.ecommerce.notification.domain.Delivery;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaDeliveryLog implements DeliveryLog {

	private final SpringDataDeliveryRepository spring;

	JpaDeliveryLog(SpringDataDeliveryRepository spring) {
		this.spring = spring;
	}

	@Override
	public Optional<Delivery> findByOrderId(UUID orderId) {
		return spring.findById(orderId).map(DeliveryEntity::toDomain);
	}

	@Override
	public Delivery save(Delivery delivery) {
		return spring.findById(delivery.orderId())
				.map(DeliveryEntity::toDomain)
				.orElseGet(() -> spring.save(DeliveryEntity.from(delivery)).toDomain());
	}
}

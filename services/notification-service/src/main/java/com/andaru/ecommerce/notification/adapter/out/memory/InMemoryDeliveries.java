package com.andaru.ecommerce.notification.adapter.out.memory;

import com.andaru.ecommerce.notification.application.port.DeliveryLog;
import com.andaru.ecommerce.notification.domain.Delivery;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
class InMemoryDeliveries implements DeliveryLog {

	private final ConcurrentHashMap<UUID, Delivery> byOrder = new ConcurrentHashMap<>();

	@Override
	public Optional<Delivery> findByOrderId(UUID orderId) {
		return Optional.ofNullable(byOrder.get(orderId));
	}

	@Override
	public Delivery save(Delivery delivery) {
		byOrder.putIfAbsent(delivery.orderId(), delivery);
		return byOrder.get(delivery.orderId());
	}
}

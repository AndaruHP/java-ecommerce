package com.andaru.ecommerce.order.adapter.out.memory;

import com.andaru.ecommerce.order.application.port.OrderRepository;
import com.andaru.ecommerce.order.domain.Order;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
class InMemoryOrderRepository implements OrderRepository {

	private final Map<UUID, Order> byId = new ConcurrentHashMap<>();

	@Override
	public Order save(Order order) {
		byId.put(order.id(), order);
		return order;
	}

	@Override
	public Optional<Order> findById(UUID id) {
		return Optional.ofNullable(byId.get(id));
	}
}

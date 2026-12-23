package com.andaru.ecommerce.order.adapter.out.persistence;

import com.andaru.ecommerce.order.application.port.OrderRepository;
import com.andaru.ecommerce.order.domain.Order;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaOrderRepository implements OrderRepository {

	private final SpringDataOrderRepository spring;

	JpaOrderRepository(SpringDataOrderRepository spring) {
		this.spring = spring;
	}

	@Override
	public Order save(Order order) {
		return spring.save(OrderEntity.from(order)).toDomain();
	}

	@Override
	public Optional<Order> findById(UUID id) {
		return spring.findById(id).map(OrderEntity::toDomain);
	}

	@Override
	public List<Order> findByBuyerId(String buyerId) {
		return spring.findByBuyerIdOrderByIdDesc(buyerId).stream().map(OrderEntity::toDomain).toList();
	}

	@Override
	public List<Order> findBySellerId(String sellerId) {
		return spring.findBySellerIdOrderByIdDesc(sellerId).stream().map(OrderEntity::toDomain).toList();
	}
}

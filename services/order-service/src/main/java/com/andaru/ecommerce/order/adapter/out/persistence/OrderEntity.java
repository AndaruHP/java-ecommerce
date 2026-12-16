package com.andaru.ecommerce.order.adapter.out.persistence;

import com.andaru.ecommerce.order.domain.Order;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "orders")
class OrderEntity {

	@Id
	private UUID id;

	@Column(nullable = false, length = 64)
	private String sku;

	@Column(nullable = false)
	private int quantity;

	@Column(nullable = false, length = 32)
	private String status;

	protected OrderEntity() {}

	static OrderEntity from(Order order) {
		var entity = new OrderEntity();
		entity.id = order.id();
		entity.sku = order.sku();
		entity.quantity = order.quantity();
		entity.status = order.status().name();
		return entity;
	}

	Order toDomain() {
		return new Order(id, sku, quantity, Order.Status.valueOf(status));
	}
}

package com.andaru.ecommerce.order.adapter.in.web;

import com.andaru.ecommerce.order.domain.Order;
import java.util.UUID;

record OrderResponse(UUID id, String sku, int quantity) {

	static OrderResponse from(Order order) {
		return new OrderResponse(order.id(), order.sku(), order.quantity());
	}
}

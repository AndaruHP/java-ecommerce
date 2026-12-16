package com.andaru.ecommerce.order.adapter.out.kafka;

import com.andaru.ecommerce.order.domain.Order;
import java.util.UUID;

record OrderPlacedMessage(UUID orderId, String sku, int quantity) {

	static final String TOPIC = "order.order.placed.v1";

	static OrderPlacedMessage from(Order order) {
		return new OrderPlacedMessage(order.id(), order.sku(), order.quantity());
	}
}

package com.andaru.ecommerce.order.adapter.out.kafka;

import com.andaru.ecommerce.order.domain.Order;
import java.util.UUID;

record OrderPlacedMessage(UUID orderId, String sku, int quantity) {

	static final String TOPIC = "order.order.placed.v1";

	static String json(Order order) {
		return "{\"orderId\":\"%s\",\"sku\":\"%s\",\"quantity\":%d}"
				.formatted(order.id(), order.sku(), order.quantity());
	}
}

package com.andaru.ecommerce.order.adapter.out.kafka;

import com.andaru.ecommerce.order.domain.Order;
import java.util.UUID;
import java.util.regex.Pattern;

record OrderPlacedMessage(UUID orderId, String sku, int quantity) {

	static final String TOPIC = "order.order.placed.v1";
	private static final Pattern JSON = Pattern.compile(
			"\\{\"orderId\":\"([0-9a-fA-F-]+)\",\"sku\":\"([^\"]+)\",\"quantity\":(\\d+)\\}");

	static String json(Order order) {
		return "{\"orderId\":\"%s\",\"sku\":\"%s\",\"quantity\":%d}"
				.formatted(order.id(), order.sku(), order.quantity());
	}

	static OrderPlacedMessage parseJson(String json) {
		var matcher = JSON.matcher(json);
		if (!matcher.matches()) {
			throw new IllegalArgumentException("not an order-placed json payload");
		}
		return new OrderPlacedMessage(
				UUID.fromString(matcher.group(1)), matcher.group(2), Integer.parseInt(matcher.group(3)));
	}
}

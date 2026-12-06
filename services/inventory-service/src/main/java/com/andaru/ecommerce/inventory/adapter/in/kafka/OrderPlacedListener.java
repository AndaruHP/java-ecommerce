package com.andaru.ecommerce.inventory.adapter.in.kafka;

import com.andaru.ecommerce.inventory.application.OrderPlacedHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
class OrderPlacedListener {

	static final String TOPIC = "order.order.placed.v1";
	static final String DLT = TOPIC + KafkaRetryConfig.DLT_SUFFIX;

	private final OrderPlacedHandler handler;

	OrderPlacedListener(OrderPlacedHandler handler) {
		this.handler = handler;
	}

	@KafkaListener(topics = TOPIC)
	void onMessage(OrderPlacedMessage message) {
		if ("POISON".equals(message.sku())) {
			throw new IllegalArgumentException("poison sku");
		}
		handler.onPlaced(message.orderId());
	}
}

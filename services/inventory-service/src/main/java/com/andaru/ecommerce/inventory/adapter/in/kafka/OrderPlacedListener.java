package com.andaru.ecommerce.inventory.adapter.in.kafka;

import com.andaru.ecommerce.inventory.application.OrderPlacedHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
class OrderPlacedListener {

	static final String TOPIC = "order.order.placed.v1";
	static final String DLT = TOPIC + KafkaRetryConfig.DLT_SUFFIX;

	private final OrderPlacedHandler handler;
	private final OrderPlacedAvro avro;

	OrderPlacedListener(OrderPlacedHandler handler, OrderPlacedAvro avro) {
		this.handler = handler;
		this.avro = avro;
	}

	@KafkaListener(topics = TOPIC)
	void onMessage(byte[] value) {
		var message = avro.decode(value);
		if ("POISON".equals(message.sku())) {
			throw new IllegalArgumentException("poison sku");
		}
		handler.onPlaced(message.orderId());
	}
}

package com.andaru.ecommerce.review.adapter.in.kafka;

import com.andaru.ecommerce.review.application.ReviewService;
import java.util.UUID;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
class OrderConfirmedListener {

	static final String TOPIC = "order.order.confirmed.v1";

	private final ReviewService reviews;
	private final JsonMapper json;

	OrderConfirmedListener(ReviewService reviews, JsonMapper json) {
		this.reviews = reviews;
		this.json = json;
	}

	@KafkaListener(topics = TOPIC)
	void onMessage(byte[] value) {
		var message = json.readValue(value, Confirmed.class);
		reviews.rememberPurchase(message.orderId(), message.sku(), message.buyerId());
	}

	record Confirmed(UUID orderId, String sku, int quantity, String voucherCode, String buyerId) {}
}

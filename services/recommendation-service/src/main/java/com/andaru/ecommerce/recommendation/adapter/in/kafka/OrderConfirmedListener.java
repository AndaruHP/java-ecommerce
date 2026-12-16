package com.andaru.ecommerce.recommendation.adapter.in.kafka;

import com.andaru.ecommerce.recommendation.application.RecommendationService;
import java.util.UUID;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
class OrderConfirmedListener {

	static final String TOPIC = "order.order.confirmed.v1";

	private final RecommendationService recommendations;
	private final JsonMapper json;

	OrderConfirmedListener(RecommendationService recommendations, JsonMapper json) {
		this.recommendations = recommendations;
		this.json = json;
	}

	@KafkaListener(topics = TOPIC)
	void onMessage(byte[] value) {
		var message = json.readValue(value, Confirmed.class);
		recommendations.recordPurchase(message.sku(), message.buyerId());
	}

	record Confirmed(UUID orderId, String sku, int quantity, String voucherCode, String buyerId) {}
}

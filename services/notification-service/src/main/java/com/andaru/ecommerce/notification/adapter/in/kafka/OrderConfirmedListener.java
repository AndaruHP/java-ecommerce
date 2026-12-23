package com.andaru.ecommerce.notification.adapter.in.kafka;

import com.andaru.ecommerce.notification.application.NotificationService;
import java.util.UUID;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
class OrderConfirmedListener {

	static final String TOPIC = "order.order.confirmed.v1";

	private final NotificationService notifications;
	private final JsonMapper json;

	OrderConfirmedListener(NotificationService notifications, JsonMapper json) {
		this.notifications = notifications;
		this.json = json;
	}

	@KafkaListener(topics = TOPIC)
	void onMessage(byte[] value) {
		var message = json.readValue(value, Confirmed.class);
		notifications.confirm(message.orderId(), message.sku(), message.quantity(), message.buyerEmail());
	}

	record Confirmed(UUID orderId, String sku, int quantity, String voucherCode, String buyerId, String buyerEmail) {}
}

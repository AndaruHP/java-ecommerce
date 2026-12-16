package com.andaru.ecommerce.notification.adapter.in.web;

import com.andaru.ecommerce.notification.domain.Delivery;
import java.time.Instant;
import java.util.UUID;

record DeliveryResponse(UUID orderId, String to, String sku, int quantity, Instant sentAt) {

	static DeliveryResponse from(Delivery delivery) {
		return new DeliveryResponse(
				delivery.orderId(), delivery.to(), delivery.sku(), delivery.quantity(), delivery.sentAt());
	}
}

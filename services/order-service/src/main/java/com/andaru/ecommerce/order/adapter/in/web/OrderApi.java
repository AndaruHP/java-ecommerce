package com.andaru.ecommerce.order.adapter.in.web;

import com.andaru.ecommerce.order.domain.Order;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

record OrderResponse(UUID id, String sku, int quantity, Order.Status status) {

	static OrderResponse from(Order order) {
		return new OrderResponse(order.id(), order.sku(), order.quantity(), order.status());
	}
}

record PaymentWebhookRequest(UUID paymentId, @NotNull UUID orderId, @NotBlank String status) {}

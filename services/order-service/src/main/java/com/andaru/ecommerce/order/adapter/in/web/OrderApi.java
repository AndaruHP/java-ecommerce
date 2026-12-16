package com.andaru.ecommerce.order.adapter.in.web;

import com.andaru.ecommerce.order.domain.Order;
import com.andaru.ecommerce.order.domain.Saga;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;

record OrderResponse(UUID id, String sku, int quantity, Order.Status status, String voucherCode, String buyerId) {

	static OrderResponse from(Order order) {
		return new OrderResponse(
				order.id(), order.sku(), order.quantity(), order.status(), order.voucherCode(), order.buyerId());
	}
}

record PaymentWebhookRequest(UUID paymentId, @NotNull UUID orderId, @NotBlank String status) {}

record SagaResponse(
		UUID orderId, Saga.Status status, Saga.Step lastStep, long version, Instant startedAt, Instant deadlineAt) {

	static SagaResponse from(Saga saga) {
		return new SagaResponse(
				saga.orderId(), saga.status(), saga.lastStep(), saga.version(), saga.startedAt(), saga.deadlineAt());
	}
}

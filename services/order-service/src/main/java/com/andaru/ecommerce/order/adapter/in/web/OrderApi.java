package com.andaru.ecommerce.order.adapter.in.web;

import com.andaru.ecommerce.order.domain.Order;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

record PlaceOrderRequest(@NotBlank String sku, @NotNull @Min(1) Integer quantity) {}

record OrderResponse(UUID id, String sku, int quantity) {

	static OrderResponse from(Order order) {
		return new OrderResponse(order.id(), order.sku(), order.quantity());
	}
}

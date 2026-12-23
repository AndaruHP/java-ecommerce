package com.andaru.ecommerce.cart.adapter.in.web;

import com.andaru.ecommerce.cart.domain.Cart;
import com.andaru.ecommerce.cart.domain.CartItem;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

record AddItemRequest(@NotBlank String sku, @NotNull @Min(1) Integer quantity) {}

record CartItemResponse(String sku, int quantity, String unitAmount, String currency) {

	static CartItemResponse from(CartItem item) {
		return new CartItemResponse(item.sku(), item.quantity(), item.unitAmount(), item.currency());
	}
}

record CartResponse(String ownerId, String sellerId, List<CartItemResponse> items) {

	static CartResponse from(Cart cart) {
		return new CartResponse(
				cart.ownerId(),
				cart.sellerId(),
				cart.items().stream().map(CartItemResponse::from).toList());
	}
}

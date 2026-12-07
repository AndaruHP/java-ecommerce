package com.andaru.ecommerce.cart.adapter.in.web;

import com.andaru.ecommerce.cart.application.CartService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/cart", version = "1.0")
public class CartController {

	private final CartService carts;

	public CartController(CartService carts) {
		this.carts = carts;
	}

	@GetMapping
	@PreAuthorize("hasRole('customer')")
	public CartResponse get(@AuthenticationPrincipal Jwt jwt) {
		return CartResponse.from(carts.get(jwt.getSubject()));
	}

	@PostMapping("/items")
	@PreAuthorize("hasRole('customer')")
	public CartResponse add(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddItemRequest request) {
		return CartResponse.from(carts.add(jwt.getSubject(), request.sku(), request.quantity()));
	}

	@DeleteMapping("/items/{sku}")
	@PreAuthorize("hasRole('customer')")
	public CartResponse remove(@AuthenticationPrincipal Jwt jwt, @PathVariable String sku) {
		return CartResponse.from(carts.remove(jwt.getSubject(), sku));
	}

	@DeleteMapping
	@PreAuthorize("hasRole('customer')")
	public CartResponse clear(@AuthenticationPrincipal Jwt jwt) {
		return CartResponse.from(carts.clear(jwt.getSubject()));
	}
}

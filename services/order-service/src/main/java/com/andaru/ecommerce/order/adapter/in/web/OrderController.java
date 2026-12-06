package com.andaru.ecommerce.order.adapter.in.web;

import com.andaru.ecommerce.order.application.OrderService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/orders", version = "1.0")
public class OrderController {

	private final OrderService orders;

	public OrderController(OrderService orders) {
		this.orders = orders;
	}

	@PostMapping
	@PreAuthorize("hasRole('customer')")
	public ResponseEntity<OrderResponse> place(
			@RequestHeader("Idempotency-Key") String idempotencyKey,
			@Valid @RequestBody PlaceOrderRequest request) {
		var created = orders.place(request.sku(), request.quantity(), idempotencyKey);
		return ResponseEntity.status(HttpStatus.CREATED).body(OrderResponse.from(created));
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasRole('customer')")
	public OrderResponse get(@PathVariable UUID id) {
		return OrderResponse.from(orders.get(id));
	}
}

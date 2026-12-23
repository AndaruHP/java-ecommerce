package com.andaru.ecommerce.order.adapter.in.web;

import com.andaru.ecommerce.order.application.OrderService;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
			@RequestHeader(value = "X-Mock-Payment", defaultValue = "SUCCESS") String mockPayment,
			@RequestHeader(value = "X-Mock-Shipping", defaultValue = "SUCCESS") String mockShipping,
			@RequestHeader(value = "X-Voucher", required = false) String voucher,
			@AuthenticationPrincipal Jwt jwt) {
		var created = orders.place(
				idempotencyKey, mockPayment, mockShipping, voucher, jwt.getSubject(), jwt.getClaimAsString("email"));
		return ResponseEntity.status(HttpStatus.CREATED).body(OrderResponse.from(created));
	}

	@GetMapping
	@PreAuthorize("hasRole('customer')")
	public List<OrderResponse> list(@AuthenticationPrincipal Jwt jwt) {
		return orders.listForBuyer(jwt.getSubject()).stream().map(OrderResponse::from).toList();
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasRole('customer')")
	public OrderResponse get(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
		return OrderResponse.from(orders.getForBuyer(id, jwt.getSubject()));
	}

	@GetMapping("/incoming")
	@PreAuthorize("hasRole('seller')")
	public List<OrderResponse> incoming(@AuthenticationPrincipal Jwt jwt) {
		return orders.listForSeller(jwt.getSubject()).stream().map(OrderResponse::from).toList();
	}

	@GetMapping("/{id}/saga")
	@PreAuthorize("hasRole('customer')")
	public SagaResponse saga(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
		return SagaResponse.from(orders.saga(id, jwt.getSubject()));
	}

	@GetMapping("/{id}/shipment")
	@PreAuthorize("hasRole('customer')")
	public ShipmentView shipment(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
		var found = orders.shipmentForBuyer(id, jwt.getSubject());
		return new ShipmentView(found.id(), found.orderId(), found.courier(), found.status());
	}

	@GetMapping("/{id}/notification")
	@PreAuthorize("hasRole('customer')")
	public NotificationView notification(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
		var found = orders.notificationForBuyer(id, jwt.getSubject());
		return new NotificationView(found.orderId(), found.to(), found.sku(), found.quantity(), found.sentAt());
	}
}

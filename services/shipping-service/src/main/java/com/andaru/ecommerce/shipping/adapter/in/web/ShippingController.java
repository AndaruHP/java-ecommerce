package com.andaru.ecommerce.shipping.adapter.in.web;

import com.andaru.ecommerce.shipping.application.ShippingService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/shipping", version = "1.0")
public class ShippingController {

	private final ShippingService shipping;

	public ShippingController(ShippingService shipping) {
		this.shipping = shipping;
	}

	@GetMapping("/rates")
	@PreAuthorize("hasRole('service')")
	public List<RateResponse> rates(@RequestParam(defaultValue = "1") int quantity) {
		return shipping.rates(quantity).stream().map(RateResponse::from).toList();
	}

	@PostMapping("/shipments")
	@PreAuthorize("hasRole('service')")
	public ResponseEntity<ShipmentResponse> create(@Valid @RequestBody CreateShipmentRequest request) {
		var created = shipping.create(
				request.orderId(), request.sku(), request.quantity(), request.courier(), request.outcome());
		return ResponseEntity.status(HttpStatus.CREATED).body(ShipmentResponse.from(created));
	}

	@GetMapping("/shipments/{id}")
	@PreAuthorize("hasRole('service')")
	public ShipmentResponse get(@PathVariable UUID id) {
		return ShipmentResponse.from(shipping.get(id));
	}

	@GetMapping("/shipments/by-order/{orderId}")
	@PreAuthorize("hasRole('service')")
	public ShipmentResponse getByOrder(@PathVariable UUID orderId) {
		return ShipmentResponse.from(shipping.getByOrderId(orderId));
	}
}

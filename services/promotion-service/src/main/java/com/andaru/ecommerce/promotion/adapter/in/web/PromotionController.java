package com.andaru.ecommerce.promotion.adapter.in.web;

import com.andaru.ecommerce.promotion.application.PromotionService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/promotions", version = "1.0")
public class PromotionController {

	private final PromotionService promotions;

	public PromotionController(PromotionService promotions) {
		this.promotions = promotions;
	}

	@PostMapping("/reservations")
	@PreAuthorize("hasRole('service')")
	public ResponseEntity<ReservationResponse> reserve(@Valid @RequestBody ReserveRequest request) {
		var reserved = promotions.reserve(request.orderId(), request.code());
		return ResponseEntity.status(HttpStatus.CREATED).body(ReservationResponse.from(reserved));
	}

	@PostMapping("/reservations/{orderId}/release")
	@PreAuthorize("hasRole('service')")
	public ResponseEntity<Void> release(@PathVariable UUID orderId) {
		promotions.release(orderId);
		return ResponseEntity.noContent().build();
	}
}

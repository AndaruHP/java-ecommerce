package com.andaru.ecommerce.payment.adapter.in.web;

import com.andaru.ecommerce.payment.application.PaymentService;
import com.andaru.ecommerce.payment.domain.Money;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/payments", version = "1.0")
public class PaymentController {

	private final PaymentService payments;

	public PaymentController(PaymentService payments) {
		this.payments = payments;
	}

	@PostMapping
	@PreAuthorize("hasRole('service')")
	public ResponseEntity<PaymentResponse> charge(@Valid @RequestBody ChargeRequest request) {
		var created = payments.charge(
				request.orderId(), request.outcome(), Money.of(request.amount(), request.currency()));
		return ResponseEntity.status(HttpStatus.CREATED).body(PaymentResponse.from(created));
	}

	@GetMapping
	@PreAuthorize("hasAnyRole('admin', 'service')")
	public List<PaymentResponse> succeeded() {
		return payments.succeeded().stream().map(PaymentResponse::from).toList();
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasRole('service')")
	public PaymentResponse get(@PathVariable UUID id) {
		return PaymentResponse.from(payments.get(id));
	}

	@PostMapping("/{id}/replay")
	@PreAuthorize("hasRole('service')")
	public PaymentResponse replay(@PathVariable UUID id) {
		return PaymentResponse.from(payments.replay(id));
	}
}

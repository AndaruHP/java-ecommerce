package com.andaru.ecommerce.payment.adapter.in.web;

import com.andaru.ecommerce.payment.domain.Payment;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

record ChargeRequest(@NotNull UUID orderId, @NotNull Payment.Outcome outcome) {}

record PaymentResponse(UUID id, UUID orderId, Payment.Outcome outcome, Payment.Status status) {

	static PaymentResponse from(Payment payment) {
		return new PaymentResponse(payment.id(), payment.orderId(), payment.outcome(), payment.status());
	}
}

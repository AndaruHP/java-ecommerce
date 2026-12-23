package com.andaru.ecommerce.payment.adapter.in.web;

import com.andaru.ecommerce.payment.domain.Money;
import com.andaru.ecommerce.payment.domain.Payment;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

record ChargeRequest(
		@NotNull UUID orderId,
		@NotNull Payment.Outcome outcome,
		@NotNull String amount,
		@NotNull String currency) {}

record MoneyView(String amount, String currency) {

	static MoneyView from(Money money) {
		if (money == null) {
			return null;
		}
		return new MoneyView(money.amount().toPlainString(), money.currency().getCurrencyCode());
	}
}

record PaymentResponse(
		UUID id,
		UUID orderId,
		Payment.Outcome outcome,
		Payment.Status status,
		MoneyView gross,
		MoneyView commission,
		MoneyView payout) {

	static PaymentResponse from(Payment payment) {
		return new PaymentResponse(
				payment.id(),
				payment.orderId(),
				payment.outcome(),
				payment.status(),
				MoneyView.from(payment.gross()),
				MoneyView.from(payment.commission()),
				MoneyView.from(payment.payout()));
	}
}

package com.andaru.ecommerce.payment.adapter.out.persistence;

import com.andaru.ecommerce.payment.domain.Money;
import com.andaru.ecommerce.payment.domain.Payment;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "payments")
class PaymentEntity {

	@Id
	private UUID id;

	@Column(name = "order_id", nullable = false)
	private UUID orderId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private Payment.Outcome outcome;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private Payment.Status status;

	@Column(name = "gross_amount", precision = 19, scale = 2)
	private BigDecimal grossAmount;

	@Column(name = "gross_currency", length = 3)
	private String grossCurrency;

	@Column(name = "commission_amount", precision = 19, scale = 2)
	private BigDecimal commissionAmount;

	@Column(name = "commission_currency", length = 3)
	private String commissionCurrency;

	@Column(name = "payout_amount", precision = 19, scale = 2)
	private BigDecimal payoutAmount;

	@Column(name = "payout_currency", length = 3)
	private String payoutCurrency;

	protected PaymentEntity() {}

	static PaymentEntity from(Payment payment) {
		var entity = new PaymentEntity();
		entity.id = payment.id();
		entity.replace(payment);
		return entity;
	}

	void replace(Payment payment) {
		this.orderId = payment.orderId();
		this.outcome = payment.outcome();
		this.status = payment.status();
		this.grossAmount = amount(payment.gross());
		this.grossCurrency = currency(payment.gross());
		this.commissionAmount = amount(payment.commission());
		this.commissionCurrency = currency(payment.commission());
		this.payoutAmount = amount(payment.payout());
		this.payoutCurrency = currency(payment.payout());
	}

	Payment toDomain() {
		return new Payment(
				id,
				orderId,
				outcome,
				status,
				money(grossAmount, grossCurrency),
				money(commissionAmount, commissionCurrency),
				money(payoutAmount, payoutCurrency));
	}

	private static BigDecimal amount(Money money) {
		return money == null ? null : money.amount();
	}

	private static String currency(Money money) {
		return money == null ? null : money.currency().getCurrencyCode();
	}

	private static Money money(BigDecimal amount, String currency) {
		if (amount == null || currency == null) {
			return null;
		}
		return Money.of(amount.toPlainString(), currency);
	}
}

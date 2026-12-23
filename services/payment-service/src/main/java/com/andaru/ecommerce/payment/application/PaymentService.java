package com.andaru.ecommerce.payment.application;

import com.andaru.ecommerce.payment.application.port.Later;
import com.andaru.ecommerce.payment.application.port.OrderWebhook;
import com.andaru.ecommerce.payment.application.port.PaymentRepository;
import com.andaru.ecommerce.payment.domain.Money;
import com.andaru.ecommerce.payment.domain.Payment;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

	private final PaymentRepository payments;
	private final OrderWebhook webhooks;
	private final Later later;

	public PaymentService(PaymentRepository payments, OrderWebhook webhooks, Later later) {
		this.payments = payments;
		this.webhooks = webhooks;
		this.later = later;
	}

	public Payment charge(UUID orderId, Payment.Outcome outcome, Money gross) {
		var payment = payments.save(new Payment(UUID.randomUUID(), orderId, outcome, Payment.Status.PENDING)
				.withLedger(gross, null, null));
		switch (outcome) {
			case SUCCESS -> complete(payment, Payment.Status.SUCCEEDED);
			case FAILURE -> complete(payment, Payment.Status.FAILED);
			case DELAY -> later.afterDelay(() -> complete(payment.id(), Payment.Status.SUCCEEDED));
		}
		return payments.findById(payment.id()).orElse(payment);
	}

	public Payment replay(UUID id) {
		var payment = get(id);
		if (payment.status() == Payment.Status.PENDING) {
			throw new StillPendingException(id);
		}
		webhooks.notify(payment);
		return payment;
	}

	public Payment get(UUID id) {
		return payments.findById(id).orElseThrow(() -> new PaymentNotFoundException(id));
	}

	public List<Payment> succeeded() {
		return payments.findAll().stream().filter(payment -> payment.status() == Payment.Status.SUCCEEDED).toList();
	}

	private void complete(UUID id, Payment.Status status) {
		payments.findById(id).ifPresent(payment -> complete(payment, status));
	}

	private void complete(Payment payment, Payment.Status status) {
		var next = payment.status() == Payment.Status.PENDING ? payment.withStatus(status) : payment;
		if (status == Payment.Status.SUCCEEDED && next.commission() == null) {
			var gross = next.gross() == null ? Payment.FAKE_GROSS : next.gross();
			var commission = gross.percent(Payment.COMMISSION_PERCENT);
			next = next.withLedger(gross, commission, gross.minus(commission));
		}
		payments.save(next);
		webhooks.notify(next);
	}
}

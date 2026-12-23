package com.andaru.ecommerce.payment.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.andaru.ecommerce.payment.application.port.Later;
import com.andaru.ecommerce.payment.application.port.OrderWebhook;
import com.andaru.ecommerce.payment.application.port.PaymentRepository;
import com.andaru.ecommerce.payment.domain.Money;
import com.andaru.ecommerce.payment.domain.Payment;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;

class PaymentServiceTest {

	@Test
	void successNotifiesSucceeded() {
		var webhooks = mock(OrderWebhook.class);
		var service = new PaymentService(new FakePayments(), webhooks, run -> {});
		var orderId = UUID.randomUUID();

		var payment = service.charge(orderId, Payment.Outcome.SUCCESS, Money.of("100000.00", "IDR"));

		assertEquals(Payment.Status.SUCCEEDED, payment.status());
		assertEquals(Payment.FAKE_GROSS, payment.gross());
		assertEquals(Money.of("10000.00", "IDR"), payment.commission());
		assertEquals(Money.of("90000.00", "IDR"), payment.payout());
		verify(webhooks).notify(payment);
	}

	@Test
	void failureNotifiesFailed() {
		var webhooks = mock(OrderWebhook.class);
		var service = new PaymentService(new FakePayments(), webhooks, run -> {});
		var payment = service.charge(UUID.randomUUID(), Payment.Outcome.FAILURE, Money.of("100000.00", "IDR"));
		assertEquals(Payment.Status.FAILED, payment.status());
		org.junit.jupiter.api.Assertions.assertNull(payment.commission());
		verify(webhooks).notify(payment);
	}

	@Test
	void succeededOmitsFailedCharges() {
		var service = new PaymentService(new FakePayments(), mock(OrderWebhook.class), run -> {});
		service.charge(UUID.randomUUID(), Payment.Outcome.SUCCESS, Money.of("100000.00", "IDR"));
		service.charge(UUID.randomUUID(), Payment.Outcome.FAILURE, Money.of("100000.00", "IDR"));
		assertEquals(1, service.succeeded().size());
		assertEquals(Payment.Status.SUCCEEDED, service.succeeded().getFirst().status());
	}

	@Test
	void delayStaysPendingUntilLaterRuns() {
		var webhooks = mock(OrderWebhook.class);
		var deferred = new ArrayList<Runnable>();
		Later later = deferred::add;
		var service = new PaymentService(new FakePayments(), webhooks, later);

		var payment = service.charge(UUID.randomUUID(), Payment.Outcome.DELAY, Money.of("100000.00", "IDR"));

		assertEquals(Payment.Status.PENDING, payment.status());
		verify(webhooks, times(0)).notify(payment);
		assertEquals(1, deferred.size());
		deferred.getFirst().run();
		var finished = service.get(payment.id());
		assertEquals(Payment.Status.SUCCEEDED, finished.status());
		assertEquals(Money.of("10000.00", "IDR"), finished.commission());
		verify(webhooks).notify(finished);
	}

	@Test
	void replaySendsTheSameWebhookAgain() {
		var webhooks = mock(OrderWebhook.class);
		var service = new PaymentService(new FakePayments(), webhooks, run -> {});
		var payment = service.charge(UUID.randomUUID(), Payment.Outcome.SUCCESS, Money.of("100000.00", "IDR"));

		service.replay(payment.id());

		verify(webhooks, times(2)).notify(payment);
	}

	@Test
	void replayWhilePendingIsRejected() {
		var service = new PaymentService(new FakePayments(), mock(OrderWebhook.class), run -> {});
		var payment = service.charge(UUID.randomUUID(), Payment.Outcome.DELAY, Money.of("100000.00", "IDR"));
		assertThrows(StillPendingException.class, () -> service.replay(payment.id()));
	}

	private static final class FakePayments implements PaymentRepository {

		private final ConcurrentHashMap<UUID, Payment> byId = new ConcurrentHashMap<>();

		@Override
		public Payment save(Payment payment) {
			byId.put(payment.id(), payment);
			return payment;
		}

		@Override
		public Optional<Payment> findById(UUID id) {
			return Optional.ofNullable(byId.get(id));
		}

		@Override
		public List<Payment> findAll() {
			return List.copyOf(byId.values());
		}
	}
}

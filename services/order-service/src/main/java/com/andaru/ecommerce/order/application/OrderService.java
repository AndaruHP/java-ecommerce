package com.andaru.ecommerce.order.application;

import com.andaru.ecommerce.order.application.port.CartClient;
import com.andaru.ecommerce.order.application.port.IdempotencyStore;
import com.andaru.ecommerce.order.application.port.InventoryClient;
import com.andaru.ecommerce.order.application.port.OrderEventPublisher;
import com.andaru.ecommerce.order.application.port.OrderRepository;
import com.andaru.ecommerce.order.application.port.PaymentClient;
import com.andaru.ecommerce.order.application.port.SagaRepository;
import com.andaru.ecommerce.order.domain.Order;
import com.andaru.ecommerce.order.domain.Saga;
import java.time.Clock;
import java.time.Duration;
import java.util.Locale;
import java.util.UUID;
import java.util.function.UnaryOperator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class OrderService {

	private final OrderRepository orders;
	private final InventoryClient inventory;
	private final OrderEventPublisher events;
	private final IdempotencyStore keys;
	private final CartClient carts;
	private final PaymentClient payments;
	private final SagaRepository sagas;
	private final Clock clock;
	private final Duration timeout;
	private final TransactionTemplate transactions;

	public OrderService(
			OrderRepository orders,
			InventoryClient inventory,
			OrderEventPublisher events,
			IdempotencyStore keys,
			CartClient carts,
			PaymentClient payments,
			SagaRepository sagas,
			Clock clock,
			@Value("${saga.timeout}") Duration timeout,
			PlatformTransactionManager transactionManager) {
		this.orders = orders;
		this.inventory = inventory;
		this.events = events;
		this.keys = keys;
		this.carts = carts;
		this.payments = payments;
		this.sagas = sagas;
		this.clock = clock;
		this.timeout = timeout;
		this.transactions = new TransactionTemplate(transactionManager);
	}

	public Order place(String idempotencyKey) {
		return place(idempotencyKey, "SUCCESS");
	}

	public Order place(String idempotencyKey, String mockPayment) {
		if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 64) {
			throw new IllegalArgumentException("Idempotency-Key must be 1..64 characters");
		}
		var outcome = parseOutcome(mockPayment);
		var existing = keys.findOrderId(idempotencyKey);
		if (existing.isPresent()) {
			return orders.findById(existing.get()).orElseThrow(() -> new OrderNotFoundException(existing.get()));
		}
		var cart = carts.get();
		if (cart.items().isEmpty()) {
			throw new EmptyCartException();
		}
		if (cart.items().size() > 1) {
			throw new SingleSkuCheckoutException(cart.items().size());
		}
		var line = cart.items().getFirst();
		var order = new Order(UUID.randomUUID(), line.sku(), line.quantity());
		inventory.reserve(order.sku(), order.quantity());
		var saved = transactions.execute(status -> {
			var created = orders.save(order);
			events.orderPlaced(created);
			keys.remember(idempotencyKey, created.id());
			sagas.save(Saga.start(created.id(), clock.instant(), timeout));
			return created;
		});
		try {
			var charged = payments.charge(saved.id(), outcome);
			applyPayment(saved.id(), charged.status());
		} catch (RuntimeException exception) {
			applyPayment(saved.id(), "FAILED");
			throw new PaymentUnavailableException(exception);
		}
		var current = get(saved.id());
		if (current.status() == Order.Status.PAID) {
			try {
				carts.clear();
			} catch (RuntimeException ignored) {
				// ponytail: Redis clear is outside the orders TX; a retry uses Idempotency-Key
			}
		}
		return current;
	}

	public synchronized void applyPayment(UUID orderId, String paymentStatus) {
		var order = get(orderId);
		if (order.status() != Order.Status.PENDING_PAYMENT) {
			return;
		}
		if ("SUCCEEDED".equals(paymentStatus)) {
			orders.save(order.paid());
			finishSaga(orderId, Saga::completed);
			return;
		}
		if ("FAILED".equals(paymentStatus)) {
			inventory.release(order.sku(), order.quantity());
			orders.save(order.failed());
			finishSaga(orderId, Saga::compensated);
		}
	}

	public synchronized void expireDue() {
		for (var saga : sagas.findExpired(clock.instant())) {
			expire(saga.orderId());
		}
	}

	public Saga saga(UUID orderId) {
		get(orderId);
		return sagas.findByOrderId(orderId).orElseThrow(() -> new SagaNotFoundException(orderId));
	}

	public Order get(UUID id) {
		return orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
	}

	private void expire(UUID orderId) {
		var saga = sagas.findByOrderId(orderId).orElse(null);
		if (saga == null || !saga.running() || clock.instant().isBefore(saga.deadlineAt())) {
			return;
		}
		var order = get(orderId);
		if (order.status() != Order.Status.PENDING_PAYMENT) {
			return;
		}
		inventory.release(order.sku(), order.quantity());
		orders.save(order.failed());
		sagas.save(saga.timedOut());
	}

	private void finishSaga(UUID orderId, UnaryOperator<Saga> next) {
		sagas.findByOrderId(orderId).ifPresent(saga -> {
			if (saga.running()) {
				sagas.save(next.apply(saga));
			}
		});
	}

	private static String parseOutcome(String mockPayment) {
		if (mockPayment == null || mockPayment.isBlank()) {
			return "SUCCESS";
		}
		var value = mockPayment.trim().toUpperCase(Locale.ROOT);
		return switch (value) {
			case "SUCCESS", "FAILURE", "DELAY" -> value;
			default -> throw new IllegalArgumentException("X-Mock-Payment must be SUCCESS, FAILURE, or DELAY");
		};
	}
}

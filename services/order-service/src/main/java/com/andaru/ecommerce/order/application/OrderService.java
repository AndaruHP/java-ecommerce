package com.andaru.ecommerce.order.application;

import com.andaru.ecommerce.order.application.port.CartClient;
import com.andaru.ecommerce.order.application.port.IdempotencyStore;
import com.andaru.ecommerce.order.application.port.InventoryClient;
import com.andaru.ecommerce.order.application.port.OrderEventPublisher;
import com.andaru.ecommerce.order.application.port.OrderRepository;
import com.andaru.ecommerce.order.application.port.PaymentClient;
import com.andaru.ecommerce.order.application.port.PromotionClient;
import com.andaru.ecommerce.order.application.port.SagaRepository;
import com.andaru.ecommerce.order.application.port.ShippingClient;
import com.andaru.ecommerce.order.domain.Order;
import com.andaru.ecommerce.order.domain.Saga;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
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
	private final ShippingClient shipping;
	private final PromotionClient promotions;
	private final SagaRepository sagas;
	private final Clock clock;
	private final Duration timeout;
	private final TransactionTemplate transactions;
	private final ConcurrentHashMap<UUID, String> mockShippingByOrder = new ConcurrentHashMap<>();

	public OrderService(
			OrderRepository orders,
			InventoryClient inventory,
			OrderEventPublisher events,
			IdempotencyStore keys,
			CartClient carts,
			PaymentClient payments,
			ShippingClient shipping,
			PromotionClient promotions,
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
		this.shipping = shipping;
		this.promotions = promotions;
		this.sagas = sagas;
		this.clock = clock;
		this.timeout = timeout;
		this.transactions = new TransactionTemplate(transactionManager);
	}

	public Order place(String idempotencyKey) {
		return place(idempotencyKey, "SUCCESS", "SUCCESS", null, "test-buyer");
	}

	public Order place(String idempotencyKey, String mockPayment) {
		return place(idempotencyKey, mockPayment, "SUCCESS", null, "test-buyer");
	}

	public Order place(String idempotencyKey, String mockPayment, String mockShipping) {
		return place(idempotencyKey, mockPayment, mockShipping, null, "test-buyer");
	}

	public Order place(String idempotencyKey, String mockPayment, String mockShipping, String voucherCode) {
		return place(idempotencyKey, mockPayment, mockShipping, voucherCode, "test-buyer");
	}

	public Order place(
			String idempotencyKey, String mockPayment, String mockShipping, String voucherCode, String buyerId) {
		if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 64) {
			throw new IllegalArgumentException("Idempotency-Key must be 1..64 characters");
		}
		if (buyerId == null || buyerId.isBlank()) {
			throw new IllegalArgumentException("buyer is required");
		}
		var outcome = parseOutcome(mockPayment);
		var shippingOutcome = parseShipping(mockShipping);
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
		var order = new Order(
				UUID.randomUUID(), line.sku(), line.quantity(), Order.Status.PENDING_PAYMENT, voucherCode, buyerId.trim());
		inventory.reserve(order.sku(), order.quantity());
		if (order.hasVoucher()) {
			try {
				promotions.reserve(order.id(), order.voucherCode());
			} catch (VoucherRejectedException exception) {
				inventory.release(order.sku(), order.quantity());
				throw exception;
			} catch (RuntimeException exception) {
				inventory.release(order.sku(), order.quantity());
				throw new PromotionUnavailableException(exception);
			}
		}
		var saved = transactions.execute(status -> {
			var created = orders.save(order);
			events.orderPlaced(created);
			keys.remember(idempotencyKey, created.id());
			var saga = Saga.start(created.id(), clock.instant(), timeout);
			if (created.hasVoucher()) {
				saga = saga.voucherReserved();
			}
			sagas.save(saga);
			return created;
		});
		mockShippingByOrder.put(saved.id(), shippingOutcome);
		try {
			var charged = payments.charge(saved.id(), outcome);
			applyPayment(saved.id(), charged.status());
		} catch (RuntimeException exception) {
			if (exception instanceof ShippingUnavailableException) {
				throw exception;
			}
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
			ship(order);
			return;
		}
		if ("FAILED".equals(paymentStatus)) {
			compensate(order);
		}
	}

	public synchronized void expireDue() {
		for (var saga : sagas.findExpired(clock.instant())) {
			expire(saga.orderId());
		}
	}

	public Saga saga(UUID orderId, String buyerId) {
		getForBuyer(orderId, buyerId);
		return sagas.findByOrderId(orderId).orElseThrow(() -> new SagaNotFoundException(orderId));
	}

	public List<Order> listForBuyer(String buyerId) {
		if (buyerId == null || buyerId.isBlank()) {
			throw new IllegalArgumentException("buyer is required");
		}
		return orders.findByBuyerId(buyerId.trim());
	}

	public Order getForBuyer(UUID id, String buyerId) {
		var order = get(id);
		if (order.buyerId() == null || !order.buyerId().equals(buyerId)) {
			throw new OrderNotOwnedException(id);
		}
		return order;
	}

	public Order get(UUID id) {
		return orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
	}

	private void ship(Order order) {
		try {
			shipping.create(
					order.id(),
					order.sku(),
					order.quantity(),
					ShippingClient.COURIER,
					mockShippingByOrder.getOrDefault(order.id(), "SUCCESS"));
		} catch (ShipmentRejectedException exception) {
			compensate(order);
			return;
		} catch (RuntimeException exception) {
			compensate(order);
			throw new ShippingUnavailableException(exception);
		}
		transactions.execute(status -> {
			events.orderConfirmed(order);
			finishSaga(order.id(), Saga::completed);
			return null;
		});
	}

	private void compensate(Order order) {
		inventory.release(order.sku(), order.quantity());
		releaseVoucher(order);
		orders.save(order.failed());
		finishSaga(order.id(), Saga::compensated);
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
		releaseVoucher(order);
		orders.save(order.failed());
		sagas.save(saga.timedOut());
	}

	private void releaseVoucher(Order order) {
		if (!order.hasVoucher()) {
			return;
		}
		try {
			promotions.release(order.id());
		} catch (RuntimeException ignored) {
			// ponytail: quota leak until promotion-service is up again
		}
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

	private static String parseShipping(String mockShipping) {
		if (mockShipping == null || mockShipping.isBlank()) {
			return "SUCCESS";
		}
		var value = mockShipping.trim().toUpperCase(Locale.ROOT);
		return switch (value) {
			case "SUCCESS", "FAILURE" -> value;
			default -> throw new IllegalArgumentException("X-Mock-Shipping must be SUCCESS or FAILURE");
		};
	}
}

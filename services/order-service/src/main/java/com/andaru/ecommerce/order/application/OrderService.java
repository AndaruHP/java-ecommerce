package com.andaru.ecommerce.order.application;

import com.andaru.ecommerce.order.application.port.CartClient;
import com.andaru.ecommerce.order.application.port.IdempotencyStore;
import com.andaru.ecommerce.order.application.port.InventoryClient;
import com.andaru.ecommerce.order.application.port.NotificationClient;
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
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.math.BigDecimal;
import java.math.RoundingMode;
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
	private final NotificationClient notifications;
	private final Set<UUID> charging = ConcurrentHashMap.newKeySet();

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
			PlatformTransactionManager transactionManager,
			NotificationClient notifications) {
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
		this.notifications = notifications;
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
		return place(idempotencyKey, mockPayment, mockShipping, voucherCode, buyerId, null);
	}

	public Order place(
			String idempotencyKey,
			String mockPayment,
			String mockShipping,
			String voucherCode,
			String buyerId,
			String buyerEmail) {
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
		var unit = parseAmount(line.unitAmount());
		if (unit.signum() <= 0) {
			throw new IllegalArgumentException("cart item is missing a price; add the SKU again");
		}
		var subtotal = unit.multiply(BigDecimal.valueOf(line.quantity())).setScale(2, RoundingMode.HALF_EVEN);
		var pending = new Order(
				UUID.randomUUID(),
				line.sku(),
				line.quantity(),
				Order.Status.PENDING_PAYMENT,
				voucherCode,
				buyerId.trim(),
				cart.sellerId(),
				buyerEmail,
				unit,
				line.currency(),
				subtotal,
				shippingOutcome);
		inventory.reserve(pending.sku(), pending.quantity());
		if (pending.hasVoucher()) {
			try {
				var reserved = promotions.reserve(pending.id(), pending.voucherCode());
				var discount = subtotal
						.multiply(BigDecimal.valueOf(reserved.percentOff()))
						.divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_EVEN);
				pending = pending.withPayable(subtotal.subtract(discount));
			} catch (VoucherRejectedException exception) {
				inventory.release(pending.sku(), pending.quantity());
				throw exception;
			} catch (RuntimeException exception) {
				inventory.release(pending.sku(), pending.quantity());
				throw new PromotionUnavailableException(exception);
			}
		}
		var order = pending;
		final Order saved;
		try {
			saved = transactions.execute(status -> {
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
		} catch (RuntimeException exception) {
			inventory.release(order.sku(), order.quantity());
			releaseVoucher(order);
			throw exception;
		}
		if (saved == null) {
			inventory.release(order.sku(), order.quantity());
			releaseVoucher(order);
			throw new IllegalStateException("order was not saved");
		}
		charging.add(saved.id());
		try {
			var charged = payments.charge(
					saved.id(), outcome, saved.payableAmount().toPlainString(), saved.currency());
			applyPayment(saved.id(), charged.status());
		} catch (RuntimeException exception) {
			if (exception instanceof ShippingUnavailableException) {
				throw exception;
			}
			applyPayment(saved.id(), "FAILED");
			throw new PaymentUnavailableException(exception);
		} finally {
			charging.remove(saved.id());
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
		if (order.status() == Order.Status.FAILED && "SUCCEEDED".equals(paymentStatus) && timedOut(orderId)) {
			recoverTimedOutPayment(order);
			return;
		}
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

	public List<Order> listForSeller(String sellerId) {
		if (sellerId == null || sellerId.isBlank()) {
			throw new IllegalArgumentException("seller is required");
		}
		return orders.findBySellerId(sellerId.trim());
	}

	public ShippingClient.Result shipmentForBuyer(UUID orderId, String buyerId) {
		getForBuyer(orderId, buyerId);
		return shipping.findByOrderId(orderId).orElseThrow(() -> new ShipmentNotFoundException(orderId));
	}

	public NotificationClient.Result notificationForBuyer(UUID orderId, String buyerId) {
		getForBuyer(orderId, buyerId);
		return notifications.findByOrderId(orderId).orElseThrow(() -> new NotificationNotFoundException(orderId));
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
					order.mockShipping());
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
		if (charging.contains(orderId)) {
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

	private boolean timedOut(UUID orderId) {
		return sagas.findByOrderId(orderId).map(saga -> saga.status() == Saga.Status.TIMED_OUT).orElse(false);
	}

	private void recoverTimedOutPayment(Order order) {
		try {
			inventory.reserve(order.sku(), order.quantity());
		} catch (RuntimeException exception) {
			return;
		}
		if (order.hasVoucher()) {
			try {
				promotions.reserve(order.id(), order.voucherCode());
			} catch (RuntimeException exception) {
				inventory.release(order.sku(), order.quantity());
				return;
			}
		}
		var paid = order.paid();
		orders.save(paid);
		ship(paid);
	}

	private void finishSaga(UUID orderId, UnaryOperator<Saga> next) {
		sagas.findByOrderId(orderId).ifPresent(saga -> {
			if (saga.running() || saga.status() == Saga.Status.TIMED_OUT) {
				sagas.save(next.apply(saga));
			}
		});
	}

	private static BigDecimal parseAmount(String raw) {
		if (raw == null || raw.isBlank()) {
			return BigDecimal.ZERO;
		}
		return new BigDecimal(raw.trim());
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

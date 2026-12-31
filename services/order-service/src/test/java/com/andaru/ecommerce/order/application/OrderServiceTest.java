package com.andaru.ecommerce.order.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;

class OrderServiceTest {

	private static final Instant T0 = Instant.parse("2026-01-01T00:00:00Z");
	private static final Duration TIMEOUT = Duration.ofSeconds(10);

	@Test
	void placeReservesThenChargesThenClearsCart() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("SUCCESS"), any(), any()))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "SUCCEEDED"));

		Order placed = fixture.service().place("k1");

		assertEquals("MUG-RED", placed.sku());
		assertEquals(2, placed.quantity());
		assertEquals("test-buyer", placed.buyerId());
		assertEquals(Order.Status.PAID, placed.status());
		assertEquals(Saga.Status.COMPLETED, fixture.sagas.byId.get(placed.id()).status());
		assertEquals(Saga.Step.SHIPPED, fixture.sagas.byId.get(placed.id()).lastStep());
		verify(fixture.inventory).reserve("MUG-RED", 2);
		verify(fixture.payments).charge(placed.id(), "SUCCESS", "150000.00", "IDR");
		verify(fixture.shipping).create(placed.id(), "MUG-RED", 2, "JNE", "SUCCESS");
		verify(fixture.promotions, never()).reserve(any(), any());
		verify(fixture.inventory, never()).release(any(), anyInt());
		verify(fixture.events).orderPlaced(any(Order.class));
		verify(fixture.events).orderConfirmed(any(Order.class));
		verify(fixture.keys).remember("k1", placed.id());
		verify(fixture.carts).clear();
	}

	@Test
	void failedChargeReleasesStockAndKeepsCart() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("FAILURE"), any(), any()))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "FAILED"));

		Order placed = fixture.service().place("k1", "FAILURE");

		assertEquals(Order.Status.FAILED, placed.status());
		assertEquals(Saga.Status.COMPENSATED, fixture.sagas.byId.get(placed.id()).status());
		verify(fixture.inventory).reserve("MUG-RED", 2);
		verify(fixture.inventory).release("MUG-RED", 2);
		verify(fixture.promotions, never()).release(any());
		verify(fixture.shipping, never()).create(any(), any(), anyInt(), any(), any());
		verify(fixture.events, never()).orderConfirmed(any());
		verify(fixture.carts, never()).clear();
	}

	@Test
	void rejectedShipmentReleasesStockAfterPayment() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("SUCCESS"), any(), any()))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "SUCCEEDED"));
		when(fixture.shipping.create(any(), any(), anyInt(), any(), any()))
				.thenThrow(new ShipmentRejectedException(UUID.randomUUID()));

		Order placed = fixture.service().place("k1", "SUCCESS", "FAILURE");

		assertEquals(Order.Status.FAILED, placed.status());
		assertEquals(Saga.Status.COMPENSATED, fixture.sagas.byId.get(placed.id()).status());
		verify(fixture.payments).charge(placed.id(), "SUCCESS", "150000.00", "IDR");
		verify(fixture.shipping).create(placed.id(), "MUG-RED", 2, "JNE", "FAILURE");
		verify(fixture.inventory).release("MUG-RED", 2);
		verify(fixture.events, never()).orderConfirmed(any());
		verify(fixture.carts, never()).clear();
	}

	@Test
	void delayedChargeLeavesOrderPendingUntilWebhook() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("DELAY"), any(), any()))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "PENDING"));
		var service = fixture.service();

		Order placed = service.place("k1", "DELAY");

		assertEquals(Order.Status.PENDING_PAYMENT, placed.status());
		assertEquals(Saga.Status.RUNNING, fixture.sagas.byId.get(placed.id()).status());
		verify(fixture.inventory, never()).release(any(), anyInt());
		verify(fixture.events, never()).orderConfirmed(any());
		verify(fixture.carts, never()).clear();

		service.applyPayment(placed.id(), "SUCCEEDED");
		assertEquals(Order.Status.PAID, fixture.stored.get().status());
		assertEquals(Saga.Status.COMPLETED, fixture.sagas.byId.get(placed.id()).status());
		assertEquals(Saga.Step.SHIPPED, fixture.sagas.byId.get(placed.id()).lastStep());
		verify(fixture.shipping).create(placed.id(), "MUG-RED", 2, "JNE", "SUCCESS");
		verify(fixture.events).orderConfirmed(any(Order.class));
		service.applyPayment(placed.id(), "SUCCEEDED");
		verify(fixture.shipping, times(1)).create(any(), any(), anyInt(), any(), any());
		verify(fixture.inventory, never()).release(any(), anyInt());
	}

	@Test
	void slowSuccessfulChargeIsNotTimedOutWhilePaymentIsInFlight() {
		var fixture = new Fixture();
		var service = fixture.service();
		when(fixture.payments.charge(any(), eq("SUCCESS"), any(), any())).thenAnswer(invocation -> {
			fixture.clock.set(T0.plusSeconds(11));
			service.expireDue();
			return new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "SUCCEEDED");
		});

		Order placed = service.place("k1");

		assertEquals(Order.Status.PAID, placed.status());
		assertEquals(Saga.Status.COMPLETED, fixture.sagas.byId.get(placed.id()).status());
		verify(fixture.inventory, never()).release(any(), anyInt());
		verify(fixture.shipping).create(placed.id(), "MUG-RED", 2, "JNE", "SUCCESS");
	}

	@Test
	void lateSuccessAfterTimeoutReservesStockAgain() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("DELAY"), any(), any()))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "PENDING"));
		var service = fixture.service();

		Order placed = service.place("k1", "DELAY");
		fixture.clock.set(T0.plusSeconds(11));
		service.expireDue();
		assertEquals(Order.Status.FAILED, fixture.stored.get().status());

		service.applyPayment(placed.id(), "SUCCEEDED");

		assertEquals(Order.Status.PAID, fixture.stored.get().status());
		assertEquals(Saga.Status.COMPLETED, fixture.sagas.byId.get(placed.id()).status());
		verify(fixture.inventory, times(2)).reserve("MUG-RED", 2);
		verify(fixture.shipping).create(placed.id(), "MUG-RED", 2, "JNE", "SUCCESS");
	}

	@Test
	void timeoutReleasesStockOnce() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("DELAY"), any(), any()))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "PENDING"));
		var service = fixture.service();

		Order placed = service.place("k1", "DELAY");
		service.expireDue();
		verify(fixture.inventory, never()).release(any(), anyInt());
		assertEquals(Saga.Status.RUNNING, fixture.sagas.byId.get(placed.id()).status());

		fixture.clock.set(T0.plusSeconds(11));
		service.expireDue();
		assertEquals(Order.Status.FAILED, fixture.stored.get().status());
		assertEquals(Saga.Status.TIMED_OUT, fixture.sagas.byId.get(placed.id()).status());
		verify(fixture.inventory, times(1)).release("MUG-RED", 2);

		service.expireDue();
		verify(fixture.inventory, times(1)).release("MUG-RED", 2);
	}

	@Test
	void duplicateFailureWebhookDoesNotReleaseTwice() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("FAILURE"), any(), any()))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "FAILED"));
		var service = fixture.service();

		Order placed = service.place("k1", "FAILURE");
		service.applyPayment(placed.id(), "FAILED");

		verify(fixture.inventory, times(1)).release("MUG-RED", 2);
	}

	@Test
	void chargeExceptionCompensatesStock() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), any(), any(), any())).thenThrow(new RuntimeException("payment down"));

		assertThrows(PaymentUnavailableException.class, () -> fixture.service().place("k1"));
		verify(fixture.inventory).release("MUG-RED", 2);
		verify(fixture.shipping, never()).create(any(), any(), anyInt(), any(), any());
		assertEquals(Order.Status.FAILED, fixture.stored.get().status());
		assertEquals(Saga.Status.COMPENSATED, fixture.sagas.byId.values().iterator().next().status());
	}

	@Test
	void voucherIsReservedAfterStockAndReleasedOnFailure() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("FAILURE"), any(), any()))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "FAILED"));
		when(fixture.promotions.reserve(any(), eq("SAVE10")))
				.thenReturn(new PromotionClient.Result(UUID.randomUUID(), "SAVE10", 10));

		Order placed = fixture.service().place("k1", "FAILURE", "SUCCESS", "save10");

		assertEquals("SAVE10", placed.voucherCode());
		assertEquals(Order.Status.FAILED, placed.status());
		assertEquals(Saga.Status.COMPENSATED, fixture.sagas.byId.get(placed.id()).status());
		assertEquals(Saga.Step.RELEASED, fixture.sagas.byId.get(placed.id()).lastStep());
		verify(fixture.inventory).reserve("MUG-RED", 2);
		verify(fixture.promotions).reserve(placed.id(), "SAVE10");
		verify(fixture.inventory).release("MUG-RED", 2);
		verify(fixture.promotions).release(placed.id());
		verify(fixture.payments).charge(placed.id(), "FAILURE", "135000.00", "IDR");
	}

	@Test
	void happyPathWithVoucherKeepsQuota() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("SUCCESS"), any(), any()))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "SUCCEEDED"));
		when(fixture.promotions.reserve(any(), eq("SAVE10")))
				.thenReturn(new PromotionClient.Result(UUID.randomUUID(), "SAVE10", 10));

		Order placed = fixture.service().place("k1", "SUCCESS", "SUCCESS", "SAVE10");

		assertEquals(Order.Status.PAID, placed.status());
		assertEquals("SAVE10", placed.voucherCode());
		assertEquals(Saga.Status.COMPLETED, fixture.sagas.byId.get(placed.id()).status());
		assertEquals(Saga.Step.SHIPPED, fixture.sagas.byId.get(placed.id()).lastStep());
		verify(fixture.promotions).reserve(placed.id(), "SAVE10");
		verify(fixture.promotions, never()).release(any());
	}

	@Test
	void persistFailureReleasesStockAndVoucher() {
		var fixture = new Fixture();
		when(fixture.promotions.reserve(any(), eq("SAVE10")))
				.thenReturn(new PromotionClient.Result(UUID.randomUUID(), "SAVE10", 10));
		org.mockito.Mockito.doThrow(new IllegalStateException("schema registry rejected the schema"))
				.when(fixture.events)
				.orderPlaced(any());

		assertThrows(
				IllegalStateException.class,
				() -> fixture.service().place("k1", "SUCCESS", "SUCCESS", "SAVE10"));
		verify(fixture.inventory).reserve("MUG-RED", 2);
		verify(fixture.inventory).release("MUG-RED", 2);
		verify(fixture.promotions).release(any());
		verify(fixture.payments, never()).charge(any(), any(), any(), any());
	}

	@Test
	void unknownVoucherReleasesStockAndSkipsOrder() {
		var fixture = new Fixture();
		when(fixture.promotions.reserve(any(), eq("NOPE"))).thenThrow(new VoucherRejectedException("NOPE"));

		assertThrows(VoucherRejectedException.class, () -> fixture.service().place("k1", "SUCCESS", "SUCCESS", "NOPE"));
		verify(fixture.inventory).reserve("MUG-RED", 2);
		verify(fixture.inventory).release("MUG-RED", 2);
		verify(fixture.orders, never()).save(any());
		verify(fixture.payments, never()).charge(any(), any(), any(), any());
		verify(fixture.promotions, never()).release(any());
		assertEquals(0, fixture.sagas.byId.size());
	}

	@Test
	void timeoutReleasesVoucher() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("DELAY"), any(), any()))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "PENDING"));
		when(fixture.promotions.reserve(any(), eq("SAVE10")))
				.thenReturn(new PromotionClient.Result(UUID.randomUUID(), "SAVE10", 10));
		var service = fixture.service();

		Order placed = service.place("k1", "DELAY", "SUCCESS", "SAVE10");
		assertEquals(Saga.Step.VOUCHER, fixture.sagas.byId.get(placed.id()).lastStep());
		fixture.clock.set(T0.plusSeconds(11));
		service.expireDue();
		verify(fixture.promotions).release(placed.id());
		assertEquals(Saga.Status.TIMED_OUT, fixture.sagas.byId.get(placed.id()).status());
	}

	@Test
	void placeDoesNotSaveWhenInventoryRejects() {
		var fixture = new Fixture();
		org.mockito.Mockito.doThrow(new InventoryRejectedException("MUG-RED", 409))
				.when(fixture.inventory)
				.reserve("MUG-RED", 2);

		assertThrows(InventoryRejectedException.class, () -> fixture.service().place("k1"));
		verify(fixture.orders, never()).save(any());
		verify(fixture.events, never()).orderPlaced(any());
		verify(fixture.keys, never()).remember(any(), any());
		verify(fixture.payments, never()).charge(any(), any(), any(), any());
		verify(fixture.shipping, never()).create(any(), any(), anyInt(), any(), any());
		verify(fixture.carts, never()).clear();
		assertEquals(0, fixture.sagas.byId.size());
	}

	@Test
	void emptyCartIsRejected() {
		var carts = mock(CartClient.class);
		when(carts.get()).thenReturn(new CartClient.Snapshot(List.of()));
		var keys = mock(IdempotencyStore.class);
		when(keys.findOrderId("k1")).thenReturn(Optional.empty());
		var service = new OrderService(
				mock(OrderRepository.class),
				mock(InventoryClient.class),
				mock(OrderEventPublisher.class),
				keys,
				carts,
				mock(PaymentClient.class),
				mock(ShippingClient.class),
				mock(PromotionClient.class),
				new FakeSagas(),
				Clock.fixed(T0, ZoneOffset.UTC),
				TIMEOUT,
				txManager(),
				mock(com.andaru.ecommerce.order.application.port.NotificationClient.class));

		assertThrows(EmptyCartException.class, () -> service.place("k1"));
	}

	@Test
	void placeWithSameKeyDoesNotReserveTwice() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("SUCCESS"), any(), any()))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "SUCCEEDED"));
		var remembered = new AtomicReference<UUID>();
		when(fixture.keys.findOrderId("dup")).thenAnswer(invocation -> Optional.ofNullable(remembered.get()));
		doAnswer(invocation -> {
					remembered.set(invocation.getArgument(1));
					return null;
				})
				.when(fixture.keys)
				.remember(eq("dup"), any());
		var service = fixture.service();

		Order first = service.place("dup");
		Order second = service.place("dup");

		assertEquals(first.id(), second.id());
		verify(fixture.inventory, times(1)).reserve("MUG-RED", 2);
		verify(fixture.payments, times(1)).charge(first.id(), "SUCCESS", "150000.00", "IDR");
		verify(fixture.events, times(1)).orderPlaced(any(Order.class));
		verify(fixture.carts, times(1)).get();
	}

	@Test
	void getForBuyerRejectsAnotherCustomersOrder() {
		var fixture = new Fixture();
		var id = UUID.fromString("00000000-0000-4000-8000-000000000099");
		when(fixture.orders.findById(id))
				.thenReturn(Optional.of(new Order(id, "MUG-RED", 1, Order.Status.PAID, null, "alice")));
		assertThrows(OrderNotOwnedException.class, () -> fixture.service().getForBuyer(id, "bob"));
	}

	@Test
	void listForBuyerUsesTheRepository() {
		var fixture = new Fixture();
		var id = UUID.fromString("00000000-0000-4000-8000-000000000099");
		when(fixture.orders.findByBuyerId("alice"))
				.thenReturn(List.of(new Order(id, "MUG-RED", 1, Order.Status.PAID, null, "alice")));
		var listed = fixture.service().listForBuyer("alice");
		assertEquals(1, listed.size());
		assertEquals(id, listed.getFirst().id());
	}

	private static PlatformTransactionManager txManager() {
		var manager = mock(PlatformTransactionManager.class);
		when(manager.getTransaction(any())).thenReturn(mock(TransactionStatus.class));
		return manager;
	}

	private static final class Fixture {

		final OrderRepository orders = mock(OrderRepository.class);
		final InventoryClient inventory = mock(InventoryClient.class);
		final OrderEventPublisher events = mock(OrderEventPublisher.class);
		final IdempotencyStore keys = mock(IdempotencyStore.class);
		final CartClient carts = mock(CartClient.class);
		final PaymentClient payments = mock(PaymentClient.class);
		final ShippingClient shipping = mock(ShippingClient.class);
		final PromotionClient promotions = mock(PromotionClient.class);
		final FakeSagas sagas = new FakeSagas();
		final MutableClock clock = new MutableClock(T0);
		final AtomicReference<Order> stored = new AtomicReference<>();

		Fixture() {
			when(keys.findOrderId("k1")).thenReturn(Optional.empty());
			when(carts.get()).thenReturn(new CartClient.Snapshot(List.of(new CartClient.Snapshot.Item("MUG-RED", 2, "75000.00", "IDR"))));
			when(orders.save(any(Order.class))).thenAnswer(invocation -> {
				stored.set(invocation.getArgument(0));
				return stored.get();
			});
			when(orders.findById(any())).thenAnswer(invocation -> Optional.ofNullable(stored.get()));
			when(shipping.create(any(), any(), anyInt(), any(), any()))
					.thenReturn(new ShippingClient.Result(UUID.randomUUID(), UUID.randomUUID(), "JNE", "CREATED"));
		}

		OrderService service() {
			return new OrderService(
					orders,
					inventory,
					events,
					keys,
					carts,
					payments,
					shipping,
					promotions,
					sagas,
					clock,
					TIMEOUT,
					txManager(),
					mock(com.andaru.ecommerce.order.application.port.NotificationClient.class));
		}
	}

	private static final class FakeSagas implements SagaRepository {

		private final ConcurrentHashMap<UUID, Saga> byId = new ConcurrentHashMap<>();

		@Override
		public Saga save(Saga saga) {
			byId.put(saga.orderId(), saga);
			return saga;
		}

		@Override
		public Optional<Saga> findByOrderId(UUID orderId) {
			return Optional.ofNullable(byId.get(orderId));
		}

		@Override
		public List<Saga> findExpired(Instant now) {
			return byId.values().stream()
					.filter(saga -> saga.running() && !saga.deadlineAt().isAfter(now))
					.toList();
		}
	}

	private static final class MutableClock extends Clock {

		private Instant instant;

		private MutableClock(Instant instant) {
			this.instant = instant;
		}

		void set(Instant instant) {
			this.instant = instant;
		}

		@Override
		public ZoneId getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return instant;
		}
	}
}

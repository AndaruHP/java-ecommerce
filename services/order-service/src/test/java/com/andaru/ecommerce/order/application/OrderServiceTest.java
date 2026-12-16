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
import com.andaru.ecommerce.order.domain.Order;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;

class OrderServiceTest {

	@Test
	void placeReservesThenChargesThenClearsCart() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("SUCCESS")))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "SUCCEEDED"));

		Order placed = fixture.service().place("k1");

		assertEquals("MUG-RED", placed.sku());
		assertEquals(2, placed.quantity());
		assertEquals(Order.Status.PAID, placed.status());
		verify(fixture.inventory).reserve("MUG-RED", 2);
		verify(fixture.payments).charge(placed.id(), "SUCCESS");
		verify(fixture.inventory, never()).release(any(), anyInt());
		verify(fixture.events).orderPlaced(any(Order.class));
		verify(fixture.keys).remember("k1", placed.id());
		verify(fixture.carts).clear();
	}

	@Test
	void failedChargeReleasesStockAndKeepsCart() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("FAILURE")))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "FAILED"));

		Order placed = fixture.service().place("k1", "FAILURE");

		assertEquals(Order.Status.FAILED, placed.status());
		verify(fixture.inventory).reserve("MUG-RED", 2);
		verify(fixture.inventory).release("MUG-RED", 2);
		verify(fixture.carts, never()).clear();
	}

	@Test
	void delayedChargeLeavesOrderPendingUntilWebhook() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("DELAY")))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "PENDING"));
		var service = fixture.service();

		Order placed = service.place("k1", "DELAY");

		assertEquals(Order.Status.PENDING_PAYMENT, placed.status());
		verify(fixture.inventory, never()).release(any(), anyInt());
		verify(fixture.carts, never()).clear();

		service.applyPayment(placed.id(), "SUCCEEDED");
		assertEquals(Order.Status.PAID, fixture.stored.get().status());
		service.applyPayment(placed.id(), "SUCCEEDED");
		verify(fixture.inventory, never()).release(any(), anyInt());
	}

	@Test
	void duplicateFailureWebhookDoesNotReleaseTwice() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("FAILURE")))
				.thenReturn(new PaymentClient.Result(UUID.randomUUID(), UUID.randomUUID(), "FAILED"));
		var service = fixture.service();

		Order placed = service.place("k1", "FAILURE");
		service.applyPayment(placed.id(), "FAILED");

		verify(fixture.inventory, times(1)).release("MUG-RED", 2);
	}

	@Test
	void chargeExceptionCompensatesStock() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), any())).thenThrow(new RuntimeException("payment down"));

		assertThrows(PaymentUnavailableException.class, () -> fixture.service().place("k1"));
		verify(fixture.inventory).release("MUG-RED", 2);
		assertEquals(Order.Status.FAILED, fixture.stored.get().status());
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
		verify(fixture.payments, never()).charge(any(), any());
		verify(fixture.carts, never()).clear();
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
				txManager());

		assertThrows(EmptyCartException.class, () -> service.place("k1"));
	}

	@Test
	void placeWithSameKeyDoesNotReserveTwice() {
		var fixture = new Fixture();
		when(fixture.payments.charge(any(), eq("SUCCESS")))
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
		verify(fixture.payments, times(1)).charge(first.id(), "SUCCESS");
		verify(fixture.events, times(1)).orderPlaced(any(Order.class));
		verify(fixture.carts, times(1)).get();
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
		final AtomicReference<Order> stored = new AtomicReference<>();

		Fixture() {
			when(keys.findOrderId("k1")).thenReturn(Optional.empty());
			when(carts.get()).thenReturn(new CartClient.Snapshot(List.of(new CartClient.Snapshot.Item("MUG-RED", 2))));
			when(orders.save(any(Order.class))).thenAnswer(invocation -> {
				stored.set(invocation.getArgument(0));
				return stored.get();
			});
			when(orders.findById(any())).thenAnswer(invocation -> Optional.ofNullable(stored.get()));
		}

		OrderService service() {
			return new OrderService(orders, inventory, events, keys, carts, payments, txManager());
		}
	}
}

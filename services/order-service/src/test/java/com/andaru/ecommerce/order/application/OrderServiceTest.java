package com.andaru.ecommerce.order.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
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
	void placeReservesThenSavesThenClearsCart() {
		var orders = mock(OrderRepository.class);
		var inventory = mock(InventoryClient.class);
		var events = mock(OrderEventPublisher.class);
		var keys = mock(IdempotencyStore.class);
		var carts = mock(CartClient.class);
		when(keys.findOrderId("k1")).thenReturn(Optional.empty());
		when(carts.get()).thenReturn(new CartClient.Snapshot(List.of(new CartClient.Snapshot.Item("MUG-RED", 2))));
		when(orders.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
		var service = new OrderService(orders, inventory, events, keys, carts, txManager());

		Order placed = service.place("k1");

		assertEquals("MUG-RED", placed.sku());
		assertEquals(2, placed.quantity());
		verify(inventory).reserve("MUG-RED", 2);
		verify(orders).save(placed);
		verify(events).orderPlaced(placed);
		verify(keys).remember("k1", placed.id());
		verify(carts).clear();
	}

	@Test
	void placeDoesNotSaveWhenInventoryRejects() {
		var orders = mock(OrderRepository.class);
		var inventory = mock(InventoryClient.class);
		var events = mock(OrderEventPublisher.class);
		var keys = mock(IdempotencyStore.class);
		var carts = mock(CartClient.class);
		when(keys.findOrderId("k1")).thenReturn(Optional.empty());
		when(carts.get()).thenReturn(new CartClient.Snapshot(List.of(new CartClient.Snapshot.Item("MUG-RED", 2))));
		org.mockito.Mockito.doThrow(new InventoryRejectedException("MUG-RED", 409))
				.when(inventory)
				.reserve("MUG-RED", 2);
		var service = new OrderService(orders, inventory, events, keys, carts, txManager());

		assertThrows(InventoryRejectedException.class, () -> service.place("k1"));
		verify(orders, never()).save(any());
		verify(events, never()).orderPlaced(any());
		verify(keys, never()).remember(any(), any());
		verify(carts, never()).clear();
	}

	@Test
	void emptyCartIsRejected() {
		var carts = mock(CartClient.class);
		when(carts.get()).thenReturn(new CartClient.Snapshot(List.of()));
		var keys = mock(IdempotencyStore.class);
		when(keys.findOrderId("k1")).thenReturn(Optional.empty());
		var service = new OrderService(
				mock(OrderRepository.class), mock(InventoryClient.class), mock(OrderEventPublisher.class), keys, carts, txManager());

		assertThrows(EmptyCartException.class, () -> service.place("k1"));
	}

	@Test
	void placeWithSameKeyDoesNotReserveTwice() {
		var orders = mock(OrderRepository.class);
		var inventory = mock(InventoryClient.class);
		var events = mock(OrderEventPublisher.class);
		var keys = mock(IdempotencyStore.class);
		var carts = mock(CartClient.class);
		var remembered = new AtomicReference<UUID>();
		when(keys.findOrderId("dup")).thenAnswer(invocation -> Optional.ofNullable(remembered.get()));
		doAnswer(invocation -> {
					remembered.set(invocation.getArgument(1));
					return null;
				})
				.when(keys)
				.remember(eq("dup"), any());
		when(carts.get()).thenReturn(new CartClient.Snapshot(List.of(new CartClient.Snapshot.Item("MUG-RED", 2))));
		when(orders.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
		when(orders.findById(any())).thenAnswer(invocation -> {
			var id = invocation.getArgument(0, UUID.class);
			return Optional.of(new Order(id, "MUG-RED", 2));
		});
		var service = new OrderService(orders, inventory, events, keys, carts, txManager());

		Order first = service.place("dup");
		Order second = service.place("dup");

		assertEquals(first.id(), second.id());
		verify(inventory, times(1)).reserve("MUG-RED", 2);
		verify(events, times(1)).orderPlaced(first);
		verify(carts, times(1)).get();
	}

	private static PlatformTransactionManager txManager() {
		var manager = mock(PlatformTransactionManager.class);
		when(manager.getTransaction(any())).thenReturn(mock(TransactionStatus.class));
		return manager;
	}
}

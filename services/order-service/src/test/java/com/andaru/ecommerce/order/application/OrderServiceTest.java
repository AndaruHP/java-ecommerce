package com.andaru.ecommerce.order.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.andaru.ecommerce.order.application.port.InventoryClient;
import com.andaru.ecommerce.order.application.port.OrderEventPublisher;
import com.andaru.ecommerce.order.application.port.OrderRepository;
import com.andaru.ecommerce.order.domain.Order;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;

class OrderServiceTest {

	@Test
	void placeReservesThenSaves() {
		var orders = mock(OrderRepository.class);
		var inventory = mock(InventoryClient.class);
		var events = mock(OrderEventPublisher.class);
		when(orders.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
		var service = new OrderService(orders, inventory, events, txManager());

		Order placed = service.place("MUG-RED", 2);

		assertEquals("MUG-RED", placed.sku());
		assertEquals(2, placed.quantity());
		verify(inventory).reserve("MUG-RED", 2);
		verify(orders).save(placed);
		verify(events).orderPlaced(placed);
	}

	@Test
	void placeDoesNotSaveWhenInventoryRejects() {
		var orders = mock(OrderRepository.class);
		var inventory = mock(InventoryClient.class);
		var events = mock(OrderEventPublisher.class);
		org.mockito.Mockito.doThrow(new InventoryRejectedException("MUG-RED", 409))
				.when(inventory)
				.reserve("MUG-RED", 2);
		var service = new OrderService(orders, inventory, events, txManager());

		assertThrows(InventoryRejectedException.class, () -> service.place("MUG-RED", 2));
		verify(orders, never()).save(any());
		verify(events, never()).orderPlaced(any());
	}

	private static PlatformTransactionManager txManager() {
		var manager = mock(PlatformTransactionManager.class);
		when(manager.getTransaction(any())).thenReturn(mock(TransactionStatus.class));
		return manager;
	}
}

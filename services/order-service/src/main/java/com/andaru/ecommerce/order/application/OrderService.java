package com.andaru.ecommerce.order.application;

import com.andaru.ecommerce.order.application.port.IdempotencyStore;
import com.andaru.ecommerce.order.application.port.InventoryClient;
import com.andaru.ecommerce.order.application.port.OrderEventPublisher;
import com.andaru.ecommerce.order.application.port.OrderRepository;
import com.andaru.ecommerce.order.domain.Order;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class OrderService {

	private final OrderRepository orders;
	private final InventoryClient inventory;
	private final OrderEventPublisher events;
	private final IdempotencyStore keys;
	private final TransactionTemplate transactions;

	public OrderService(
			OrderRepository orders,
			InventoryClient inventory,
			OrderEventPublisher events,
			IdempotencyStore keys,
			PlatformTransactionManager transactionManager) {
		this.orders = orders;
		this.inventory = inventory;
		this.events = events;
		this.keys = keys;
		this.transactions = new TransactionTemplate(transactionManager);
	}

	public Order place(String sku, int quantity, String idempotencyKey) {
		if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 64) {
			throw new IllegalArgumentException("Idempotency-Key must be 1..64 characters");
		}
		var existing = keys.findOrderId(idempotencyKey);
		if (existing.isPresent()) {
			return orders.findById(existing.get()).orElseThrow(() -> new OrderNotFoundException(existing.get()));
		}
		var order = new Order(UUID.randomUUID(), sku, quantity);
		inventory.reserve(order.sku(), order.quantity());
		return transactions.execute(status -> {
			var saved = orders.save(order);
			events.orderPlaced(saved);
			keys.remember(idempotencyKey, saved.id());
			return saved;
		});
	}

	public Order get(UUID id) {
		return orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
	}
}

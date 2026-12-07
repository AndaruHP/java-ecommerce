package com.andaru.ecommerce.order.application;

import com.andaru.ecommerce.order.application.port.CartClient;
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
	private final CartClient carts;
	private final TransactionTemplate transactions;

	public OrderService(
			OrderRepository orders,
			InventoryClient inventory,
			OrderEventPublisher events,
			IdempotencyStore keys,
			CartClient carts,
			PlatformTransactionManager transactionManager) {
		this.orders = orders;
		this.inventory = inventory;
		this.events = events;
		this.keys = keys;
		this.carts = carts;
		this.transactions = new TransactionTemplate(transactionManager);
	}

	public Order place(String idempotencyKey) {
		if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 64) {
			throw new IllegalArgumentException("Idempotency-Key must be 1..64 characters");
		}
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
			return created;
		});
		try {
			carts.clear();
		} catch (RuntimeException ignored) {
			// ponytail: Redis clear is outside the orders TX; a retry uses Idempotency-Key
		}
		return saved;
	}

	public Order get(UUID id) {
		return orders.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
	}
}

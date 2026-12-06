package com.andaru.ecommerce.order.application.port;

import java.util.Optional;
import java.util.UUID;

public interface IdempotencyStore {

	Optional<UUID> findOrderId(String key);

	void remember(String key, UUID orderId);
}

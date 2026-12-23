package com.andaru.ecommerce.order.application.port;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface NotificationClient {

	record Result(UUID orderId, String to, String sku, int quantity, Instant sentAt) {}

	Optional<Result> findByOrderId(UUID orderId);
}

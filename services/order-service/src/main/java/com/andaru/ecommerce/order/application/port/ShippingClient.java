package com.andaru.ecommerce.order.application.port;

import java.util.UUID;

public interface ShippingClient {

	String COURIER = "JNE";

	record Result(UUID id, UUID orderId, String courier, String status) {}

	Result create(UUID orderId, String sku, int quantity, String courier, String outcome);

	java.util.Optional<Result> findByOrderId(UUID orderId);
}

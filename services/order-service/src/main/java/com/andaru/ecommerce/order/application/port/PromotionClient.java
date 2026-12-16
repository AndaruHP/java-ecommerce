package com.andaru.ecommerce.order.application.port;

import java.util.UUID;

public interface PromotionClient {

	record Result(UUID orderId, String code, int percentOff) {}

	Result reserve(UUID orderId, String code);

	void release(UUID orderId);
}

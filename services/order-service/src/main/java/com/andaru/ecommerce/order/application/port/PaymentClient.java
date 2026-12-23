package com.andaru.ecommerce.order.application.port;

import java.util.UUID;

public interface PaymentClient {

	record Result(UUID id, UUID orderId, String status) {}

	Result charge(UUID orderId, String outcome, String amount, String currency);
}

package com.andaru.ecommerce.order.adapter.out.kafka;

import com.andaru.ecommerce.order.domain.Order;
import java.util.UUID;

record OrderConfirmedMessage(UUID orderId, String sku, int quantity, String voucherCode) {

	static final String TOPIC = "order.order.confirmed.v1";

	static OrderConfirmedMessage from(Order order) {
		return new OrderConfirmedMessage(order.id(), order.sku(), order.quantity(), order.voucherCode());
	}
}

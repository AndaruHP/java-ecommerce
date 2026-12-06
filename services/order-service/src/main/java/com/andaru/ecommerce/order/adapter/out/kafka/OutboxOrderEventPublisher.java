package com.andaru.ecommerce.order.adapter.out.kafka;

import com.andaru.ecommerce.order.application.port.OrderEventPublisher;
import com.andaru.ecommerce.order.application.port.Outbox;
import com.andaru.ecommerce.order.domain.Order;
import org.springframework.stereotype.Component;

@Component
class OutboxOrderEventPublisher implements OrderEventPublisher {

	private final Outbox outbox;

	OutboxOrderEventPublisher(Outbox outbox) {
		this.outbox = outbox;
	}

	@Override
	public void orderPlaced(Order order) {
		outbox.enqueue(OrderPlacedMessage.TOPIC, order.id().toString(), OrderPlacedMessage.json(order));
	}
}

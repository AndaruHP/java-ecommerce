package com.andaru.ecommerce.order.adapter.out.kafka;

import com.andaru.ecommerce.order.application.port.OrderEventPublisher;
import com.andaru.ecommerce.order.domain.Order;
import java.util.concurrent.TimeUnit;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
class KafkaOrderEventPublisher implements OrderEventPublisher {

	static final String TOPIC = "order.order.placed.v1";

	private final KafkaTemplate<String, OrderPlacedMessage> kafka;

	KafkaOrderEventPublisher(KafkaTemplate<String, OrderPlacedMessage> kafka) {
		this.kafka = kafka;
	}

	@Override
	public void orderPlaced(Order order) {
		try {
			kafka.send(TOPIC, order.id().toString(), new OrderPlacedMessage(order.id(), order.sku(), order.quantity()))
					.get(5, TimeUnit.SECONDS);
		} catch (Exception exception) {
			throw new IllegalStateException("failed to publish order.order.placed.v1", exception);
		}
	}
}

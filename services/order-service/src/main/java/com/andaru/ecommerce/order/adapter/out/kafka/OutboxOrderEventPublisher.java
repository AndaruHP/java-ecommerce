package com.andaru.ecommerce.order.adapter.out.kafka;

import com.andaru.ecommerce.order.application.port.OrderEventPublisher;
import com.andaru.ecommerce.order.application.port.Outbox;
import com.andaru.ecommerce.order.domain.Order;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;
import org.springframework.stereotype.Component;

@Component
class OutboxOrderEventPublisher implements OrderEventPublisher {

	private final Outbox outbox;
	private final OrderPlacedAvro avro;
	private final Tracer tracer;
	private final Propagator propagator;

	OutboxOrderEventPublisher(Outbox outbox, OrderPlacedAvro avro, Tracer tracer, Propagator propagator) {
		this.outbox = outbox;
		this.avro = avro;
		this.tracer = tracer;
		this.propagator = propagator;
	}

	@Override
	public void orderPlaced(Order order) {
		outbox.enqueue(
				OrderPlacedMessage.TOPIC,
				order.id().toString(),
				avro.encode(OrderPlacedMessage.from(order)),
				TraceParents.current(tracer, propagator));
	}
}

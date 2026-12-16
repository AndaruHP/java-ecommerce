package com.andaru.ecommerce.order.adapter.out.kafka;

import com.andaru.ecommerce.order.application.port.Outbox;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;
import java.util.concurrent.TimeUnit;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class OutboxPoller {

	private final Outbox outbox;
	private final KafkaTemplate<String, byte[]> kafka;
	private final OrderPlacedAvro avro;
	private final Tracer tracer;
	private final Propagator propagator;

	OutboxPoller(
			Outbox outbox,
			KafkaTemplate<String, byte[]> kafka,
			OrderPlacedAvro avro,
			Tracer tracer,
			Propagator propagator) {
		this.outbox = outbox;
		this.kafka = kafka;
		this.avro = avro;
		this.tracer = tracer;
		this.propagator = propagator;
	}

	@Scheduled(fixedDelayString = "${outbox.poll-delay-ms:500}", initialDelayString = "${outbox.poll-delay-ms:500}")
	@Transactional
	public void publishBatch() {
		for (var row : outbox.claimUnpublished(20)) {
			var span = TraceParents.follow(propagator, row.traceparent());
			try {
				publish(row, span);
			} catch (Exception exception) {
				throw new IllegalStateException("failed to publish " + row.topic(), exception);
			} finally {
				if (span != null) {
					span.end();
				}
			}
			outbox.markPublished(row.id());
		}
	}

	private void publish(Outbox.Message row, Span span) throws Exception {
		var payload = avro.encode(OrderPlacedMessage.parseJson(row.payload()));
		if (span == null) {
			kafka.send(row.topic(), row.key(), payload).get(5, TimeUnit.SECONDS);
			return;
		}
		try (var ignored = tracer.withSpan(span)) {
			kafka.send(row.topic(), row.key(), payload).get(5, TimeUnit.SECONDS);
		}
	}
}

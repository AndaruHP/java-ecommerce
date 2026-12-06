package com.andaru.ecommerce.order.adapter.out.kafka;

import com.andaru.ecommerce.order.application.port.Outbox;
import java.util.concurrent.TimeUnit;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class OutboxPoller {

	private final Outbox outbox;
	private final KafkaTemplate<String, String> kafka;

	OutboxPoller(Outbox outbox, KafkaTemplate<String, String> kafka) {
		this.outbox = outbox;
		this.kafka = kafka;
	}

	@Scheduled(fixedDelayString = "${outbox.poll-delay-ms:500}")
	@Transactional
	public void publishBatch() {
		for (var row : outbox.claimUnpublished(20)) {
			try {
				kafka.send(row.topic(), row.key(), row.payload()).get(5, TimeUnit.SECONDS);
			} catch (Exception exception) {
				throw new IllegalStateException("failed to publish " + row.topic(), exception);
			}
			outbox.markPublished(row.id());
		}
	}
}

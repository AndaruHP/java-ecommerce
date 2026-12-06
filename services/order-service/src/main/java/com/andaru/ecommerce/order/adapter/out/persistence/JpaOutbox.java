package com.andaru.ecommerce.order.adapter.out.persistence;

import com.andaru.ecommerce.order.application.port.Outbox;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaOutbox implements Outbox {

	private final SpringDataOutboxRepository spring;

	JpaOutbox(SpringDataOutboxRepository spring) {
		this.spring = spring;
	}

	@Override
	public void enqueue(String topic, String key, String payload, String traceparent) {
		spring.save(OutboxEntity.queued(topic, key, payload, traceparent));
	}

	@Override
	public List<Message> claimUnpublished(int batch) {
		return spring.lockUnpublished(batch).stream().map(OutboxEntity::toMessage).toList();
	}

	@Override
	public void markPublished(UUID id) {
		spring.markPublished(id, Instant.now());
	}
}

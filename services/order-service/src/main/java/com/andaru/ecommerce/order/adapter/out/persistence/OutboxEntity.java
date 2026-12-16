package com.andaru.ecommerce.order.adapter.out.persistence;

import com.andaru.ecommerce.order.application.port.Outbox;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "outbox")
class OutboxEntity {

	@Id
	private UUID id;

	@Column(nullable = false, length = 128)
	private String topic;

	@Column(name = "message_key", nullable = false, length = 64)
	private String messageKey;

	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(nullable = false, columnDefinition = "BYTEA")
	private byte[] payload;

	@Column(length = 55)
	private String traceparent;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "published_at")
	private Instant publishedAt;

	protected OutboxEntity() {}

	static OutboxEntity queued(String topic, String key, byte[] payload, String traceparent) {
		var entity = new OutboxEntity();
		entity.id = UUID.randomUUID();
		entity.topic = topic;
		entity.messageKey = key;
		entity.payload = payload;
		entity.traceparent = traceparent;
		entity.createdAt = Instant.now();
		return entity;
	}

	Outbox.Message toMessage() {
		return new Outbox.Message(id, topic, messageKey, payload, traceparent);
	}
}

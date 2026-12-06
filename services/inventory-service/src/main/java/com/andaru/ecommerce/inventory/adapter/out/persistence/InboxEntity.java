package com.andaru.ecommerce.inventory.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inbox")
class InboxEntity {

	@Id
	@Column(name = "event_id")
	private UUID eventId;

	@Column(name = "received_at", nullable = false)
	private Instant receivedAt;

	protected InboxEntity() {}

	static InboxEntity of(UUID eventId) {
		var entity = new InboxEntity();
		entity.eventId = eventId;
		entity.receivedAt = Instant.now();
		return entity;
	}
}

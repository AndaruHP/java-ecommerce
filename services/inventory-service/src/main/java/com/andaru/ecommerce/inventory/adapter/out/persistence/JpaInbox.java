package com.andaru.ecommerce.inventory.adapter.out.persistence;

import com.andaru.ecommerce.inventory.application.port.Inbox;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

@Repository
class JpaInbox implements Inbox {

	private final SpringDataInboxRepository spring;

	JpaInbox(SpringDataInboxRepository spring) {
		this.spring = spring;
	}

	@Override
	public boolean record(UUID eventId) {
		if (spring.existsById(eventId)) {
			return false;
		}
		try {
			spring.saveAndFlush(InboxEntity.of(eventId));
			return true;
		} catch (DataIntegrityViolationException ignored) {
			return false;
		}
	}

	@Override
	public boolean contains(UUID eventId) {
		return spring.existsById(eventId);
	}
}

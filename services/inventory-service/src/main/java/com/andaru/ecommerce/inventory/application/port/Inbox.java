package com.andaru.ecommerce.inventory.application.port;

import java.util.UUID;

public interface Inbox {

	boolean record(UUID eventId);

	boolean contains(UUID eventId);
}

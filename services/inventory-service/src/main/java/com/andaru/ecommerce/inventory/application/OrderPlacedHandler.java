package com.andaru.ecommerce.inventory.application;

import com.andaru.ecommerce.inventory.application.port.Inbox;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class OrderPlacedHandler {

	private final Inbox inbox;

	public OrderPlacedHandler(Inbox inbox) {
		this.inbox = inbox;
	}

	public void onPlaced(UUID orderId) {
		inbox.record(orderId);
	}

	public boolean heard(UUID orderId) {
		return inbox.contains(orderId);
	}
}

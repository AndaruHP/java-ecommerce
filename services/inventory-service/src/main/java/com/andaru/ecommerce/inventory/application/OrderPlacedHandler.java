package com.andaru.ecommerce.inventory.application;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class OrderPlacedHandler {

	private final Set<UUID> heard = ConcurrentHashMap.newKeySet();

	public void onPlaced(UUID orderId) {
		heard.add(orderId);
	}

	public boolean heard(UUID orderId) {
		return heard.contains(orderId);
	}
}

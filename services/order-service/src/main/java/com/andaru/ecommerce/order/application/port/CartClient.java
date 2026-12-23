package com.andaru.ecommerce.order.application.port;

import java.util.List;

public interface CartClient {

	record Snapshot(List<Item> items, String sellerId) {
		public Snapshot(List<Item> items) {
			this(items, null);
		}
		public record Item(String sku, int quantity, String unitAmount, String currency) {}
	}

	Snapshot get();

	void clear();
}

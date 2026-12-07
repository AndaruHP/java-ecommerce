package com.andaru.ecommerce.order.application.port;

import java.util.List;

public interface CartClient {

	record Snapshot(List<Item> items) {
		public record Item(String sku, int quantity) {}
	}

	Snapshot get();

	void clear();
}

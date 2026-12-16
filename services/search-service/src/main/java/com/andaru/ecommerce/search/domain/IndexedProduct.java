package com.andaru.ecommerce.search.domain;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record IndexedProduct(UUID id, String name, String sellerId, List<String> skus, boolean hidden) {

	public IndexedProduct(UUID id, String name, String sellerId, List<String> skus) {
		this(id, name, sellerId, skus, false);
	}

	public IndexedProduct {
		Objects.requireNonNull(id, "id");
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException("name must not be blank");
		}
		if (sellerId == null || sellerId.isBlank()) {
			throw new IllegalArgumentException("sellerId must not be blank");
		}
		skus = skus == null ? List.of() : List.copyOf(skus);
		name = name.trim();
		sellerId = sellerId.trim();
	}

	public boolean matches(String query) {
		if (hidden) {
			return false;
		}
		if (query == null || query.isBlank()) {
			return true;
		}
		var needle = query.trim().toLowerCase();
		if (name.toLowerCase().contains(needle)) {
			return true;
		}
		return skus.stream().anyMatch(sku -> sku.toLowerCase().contains(needle));
	}
}

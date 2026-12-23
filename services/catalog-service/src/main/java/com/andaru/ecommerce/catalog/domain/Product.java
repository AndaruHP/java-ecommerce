package com.andaru.ecommerce.catalog.domain;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class Product {

	private final UUID id;
	private final String name;
	private final String sellerId;
	private final List<Sku> skus;
	private final boolean hidden;

	public Product(UUID id, String name, List<Sku> skus, String sellerId) {
		this(id, name, skus, sellerId, false);
	}

	public Product(UUID id, String name, List<Sku> skus, String sellerId, boolean hidden) {
		this.id = Objects.requireNonNull(id, "id");
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException("name must not be blank");
		}
		if (sellerId == null || sellerId.isBlank()) {
			throw new IllegalArgumentException("sellerId must not be blank");
		}
		this.sellerId = sellerId.trim();
		if (skus == null || skus.isEmpty()) {
			throw new IllegalArgumentException("product must have at least one SKU");
		}
		var codes = new HashSet<String>();
		for (Sku sku : skus) {
			if (!codes.add(sku.code())) {
				throw new IllegalArgumentException("SKU codes must be unique");
			}
		}
		this.name = name.trim();
		this.skus = List.copyOf(skus);
		this.hidden = hidden;
	}

	public UUID id() {
		return id;
	}

	public String name() {
		return name;
	}

	public String sellerId() {
		return sellerId;
	}

	public List<Sku> skus() {
		return skus;
	}

	public boolean hidden() {
		return hidden;
	}

	public Product rename(String name) {
		return new Product(id, name, skus, sellerId, hidden);
	}

	public Product hide() {
		return new Product(id, name, skus, sellerId, true);
	}

	public Product unhide() {
		return new Product(id, name, skus, sellerId, false);
	}
}

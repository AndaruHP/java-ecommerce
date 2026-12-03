package com.andaru.ecommerce.catalog.domain;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class Product {

	private final UUID id;
	private final String name;
	private final List<Sku> skus;

	public Product(UUID id, String name, List<Sku> skus) {
		this.id = Objects.requireNonNull(id, "id");
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException("name must not be blank");
		}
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
	}

	public UUID id() {
		return id;
	}

	public String name() {
		return name;
	}

	public List<Sku> skus() {
		return skus;
	}
}

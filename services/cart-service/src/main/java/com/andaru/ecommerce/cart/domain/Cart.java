package com.andaru.ecommerce.cart.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Cart {

	private final String ownerId;
	private final String sellerId;
	private final List<CartItem> items;

	public Cart(String ownerId, String sellerId, List<CartItem> items) {
		if (ownerId == null || ownerId.isBlank()) {
			throw new IllegalArgumentException("ownerId must not be blank");
		}
		this.ownerId = ownerId.trim();
		this.items = List.copyOf(Objects.requireNonNull(items, "items"));
		if (this.items.isEmpty()) {
			this.sellerId = null;
		} else {
			if (sellerId == null || sellerId.isBlank()) {
				throw new IllegalArgumentException("sellerId must not be blank when the cart has items");
			}
			this.sellerId = sellerId.trim();
		}
	}

	public static Cart empty(String ownerId) {
		return new Cart(ownerId, null, List.of());
	}

	public Cart add(String sku, int quantity, String sellerId) {
		return add(sku, quantity, sellerId, "0.00", "IDR");
	}

	public Cart add(String sku, int quantity, String sellerId, String unitAmount, String currency) {
		if (this.sellerId != null && !this.sellerId.equals(sellerId)) {
			throw new MixedSellerException(this.sellerId, sellerId);
		}
		var merged = new ArrayList<CartItem>();
		var found = false;
		for (var item : items) {
			if (item.sku().equals(sku)) {
				merged.add(new CartItem(sku, item.quantity() + quantity, unitAmount, currency));
				found = true;
			} else {
				merged.add(item);
			}
		}
		if (!found) {
			merged.add(new CartItem(sku, quantity, unitAmount, currency));
		}
		return new Cart(ownerId, sellerId, merged);
	}

	public Cart remove(String sku) {
		var kept = items.stream().filter(item -> !item.sku().equals(sku)).toList();
		if (kept.isEmpty()) {
			return empty(ownerId);
		}
		return new Cart(ownerId, sellerId, kept);
	}

	public String ownerId() {
		return ownerId;
	}

	public String sellerId() {
		return sellerId;
	}

	public List<CartItem> items() {
		return items;
	}
}

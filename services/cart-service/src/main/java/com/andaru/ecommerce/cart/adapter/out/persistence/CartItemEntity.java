package com.andaru.ecommerce.cart.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "cart_items")
class CartItemEntity {

	@EmbeddedId
	private CartItemId id;

	@Column(nullable = false)
	private int quantity;

	@Column(name = "unit_amount", nullable = false, precision = 19, scale = 2)
	private BigDecimal unitAmount;

	@Column(nullable = false, length = 3)
	private String currency;

	protected CartItemEntity() {}

	CartItemEntity(String ownerId, String sku, int quantity, BigDecimal unitAmount, String currency) {
		this.id = new CartItemId(ownerId, sku);
		this.quantity = quantity;
		this.unitAmount = unitAmount;
		this.currency = currency;
	}

	CartItemId id() {
		return id;
	}

	int quantity() {
		return quantity;
	}

	BigDecimal unitAmount() {
		return unitAmount;
	}

	String currency() {
		return currency;
	}
}

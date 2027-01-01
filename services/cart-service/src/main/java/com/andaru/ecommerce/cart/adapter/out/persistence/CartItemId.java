package com.andaru.ecommerce.cart.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
class CartItemId implements Serializable {

	@Column(name = "owner_id", length = 64)
	private String ownerId;

	@Column(length = 64)
	private String sku;

	protected CartItemId() {}

	CartItemId(String ownerId, String sku) {
		this.ownerId = ownerId;
		this.sku = sku;
	}

	String ownerId() {
		return ownerId;
	}

	String sku() {
		return sku;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof CartItemId that)) {
			return false;
		}
		return Objects.equals(ownerId, that.ownerId) && Objects.equals(sku, that.sku);
	}

	@Override
	public int hashCode() {
		return Objects.hash(ownerId, sku);
	}
}

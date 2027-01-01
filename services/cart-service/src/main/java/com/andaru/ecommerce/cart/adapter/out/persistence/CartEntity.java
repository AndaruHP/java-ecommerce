package com.andaru.ecommerce.cart.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "carts")
class CartEntity {

	@Id
	@Column(name = "owner_id", length = 64)
	private String ownerId;

	@Column(name = "seller_id", nullable = false, length = 64)
	private String sellerId;

	protected CartEntity() {}

	CartEntity(String ownerId, String sellerId) {
		this.ownerId = ownerId;
		this.sellerId = sellerId;
	}

	String ownerId() {
		return ownerId;
	}

	String sellerId() {
		return sellerId;
	}
}

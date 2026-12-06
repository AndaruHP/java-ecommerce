package com.andaru.ecommerce.identity.adapter.out.persistence;

import com.andaru.ecommerce.identity.domain.Address;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "addresses")
class AddressEntity {

	@Id
	private UUID id;

	@Column(nullable = false)
	private String line1;

	@Column(nullable = false)
	private String city;

	@Column(name = "postal_code", nullable = false)
	private String postalCode;

	protected AddressEntity() {}

	static AddressEntity from(Address address) {
		var entity = new AddressEntity();
		entity.id = address.id();
		entity.line1 = address.line1();
		entity.city = address.city();
		entity.postalCode = address.postalCode();
		return entity;
	}

	UUID id() {
		return id;
	}

	Address toDomain() {
		return new Address(id, line1, city, postalCode);
	}
}

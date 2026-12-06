package com.andaru.ecommerce.identity.domain;

import java.util.Objects;
import java.util.UUID;

public record Address(UUID id, String line1, String city, String postalCode) {

	public Address {
		Objects.requireNonNull(id, "id");
		if (line1 == null || line1.isBlank()) {
			throw new IllegalArgumentException("line1 must not be blank");
		}
		if (city == null || city.isBlank()) {
			throw new IllegalArgumentException("city must not be blank");
		}
		if (postalCode == null || postalCode.isBlank()) {
			throw new IllegalArgumentException("postalCode must not be blank");
		}
		line1 = line1.trim();
		city = city.trim();
		postalCode = postalCode.trim();
	}
}

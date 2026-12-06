package com.andaru.ecommerce.identity.adapter.in.web;

import com.andaru.ecommerce.identity.domain.Address;
import java.util.UUID;

record AddressResponse(UUID id, String line1, String city, String postalCode) {

	static AddressResponse from(Address address) {
		return new AddressResponse(address.id(), address.line1(), address.city(), address.postalCode());
	}
}

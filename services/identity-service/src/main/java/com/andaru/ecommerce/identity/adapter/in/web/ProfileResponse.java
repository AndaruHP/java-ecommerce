package com.andaru.ecommerce.identity.adapter.in.web;

import com.andaru.ecommerce.identity.domain.Profile;
import com.andaru.ecommerce.identity.domain.SellerStatus;
import java.util.List;
import java.util.UUID;

record ProfileResponse(
		UUID id,
		String displayName,
		List<AddressResponse> addresses,
		UUID sellerApplicationId,
		SellerStatus sellerStatus) {

	static ProfileResponse from(Profile profile) {
		var application = profile.sellerApplication();
		return new ProfileResponse(
				profile.id(),
				profile.displayName(),
				profile.addresses().stream().map(AddressResponse::from).toList(),
				application == null ? null : application.id(),
				application == null ? null : application.status());
	}
}

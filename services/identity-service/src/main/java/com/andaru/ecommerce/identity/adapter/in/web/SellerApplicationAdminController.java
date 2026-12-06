package com.andaru.ecommerce.identity.adapter.in.web;

import com.andaru.ecommerce.identity.application.IdentityService;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/seller-applications", version = "1.0")
class SellerApplicationAdminController {

	private final IdentityService identities;

	SellerApplicationAdminController(IdentityService identities) {
		this.identities = identities;
	}

	@GetMapping
	@PreAuthorize("hasRole('admin')")
	List<ProfileResponse> pending() {
		return identities.pendingSellers().stream().map(ProfileResponse::from).toList();
	}

	@PostMapping("/{id}/approve")
	@PreAuthorize("hasRole('admin')")
	ProfileResponse approve(@PathVariable UUID id) {
		return ProfileResponse.from(identities.approve(id));
	}

	@PostMapping("/{id}/reject")
	@PreAuthorize("hasRole('admin')")
	ProfileResponse reject(@PathVariable UUID id) {
		return ProfileResponse.from(identities.reject(id));
	}
}

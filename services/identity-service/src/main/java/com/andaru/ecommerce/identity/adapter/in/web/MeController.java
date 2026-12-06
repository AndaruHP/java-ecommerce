package com.andaru.ecommerce.identity.adapter.in.web;

import com.andaru.ecommerce.identity.application.IdentityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/me", version = "1.0")
class MeController {

	private final IdentityService identities;

	MeController(IdentityService identities) {
		this.identities = identities;
	}

	@GetMapping
	ProfileResponse me(@AuthenticationPrincipal Jwt jwt) {
		return ProfileResponse.from(identities.me(jwt.getSubject(), jwt.getClaimAsString("preferred_username")));
	}

	@PutMapping
	ProfileResponse rename(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RenameProfileRequest request) {
		return ProfileResponse.from(identities.rename(jwt.getSubject(), request.displayName()));
	}

	@PostMapping("/addresses")
	ResponseEntity<AddressResponse> addAddress(
			@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddAddressRequest request) {
		var address = identities.addAddress(jwt.getSubject(), request.line1(), request.city(), request.postalCode());
		return ResponseEntity.status(HttpStatus.CREATED).body(AddressResponse.from(address));
	}

	@PostMapping("/seller-application")
	ProfileResponse apply(@AuthenticationPrincipal Jwt jwt) {
		return ProfileResponse.from(identities.applyAsSeller(jwt.getSubject()));
	}
}

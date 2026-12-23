package com.andaru.ecommerce.admin.adapter.in.web;

import com.andaru.ecommerce.admin.application.AdminService;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/admin", version = "1.0")
public class AdminController {

	private final AdminService admin;

	public AdminController(AdminService admin) {
		this.admin = admin;
	}

	@GetMapping("/seller-applications")
	@PreAuthorize("hasRole('admin')")
	public List<SellerApplicationResponse> pending(@AuthenticationPrincipal Jwt jwt) {
		return admin.pendingSellers(jwt.getTokenValue()).stream().map(SellerApplicationResponse::from).toList();
	}

	@PostMapping("/seller-applications/{id}/approve")
	@PreAuthorize("hasRole('admin')")
	public SellerApplicationResponse approve(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
		return SellerApplicationResponse.from(admin.approveSeller(id, jwt.getTokenValue()));
	}

	@PostMapping("/seller-applications/{id}/reject")
	@PreAuthorize("hasRole('admin')")
	public SellerApplicationResponse reject(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
		return SellerApplicationResponse.from(admin.rejectSeller(id, jwt.getTokenValue()));
	}

	@PostMapping("/products/{id}/hide")
	@PreAuthorize("hasRole('admin')")
	public ResponseEntity<Void> hide(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
		admin.hideProduct(id, jwt.getTokenValue());
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/products/{id}/unhide")
	@PreAuthorize("hasRole('admin')")
	public ResponseEntity<Void> unhide(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
		admin.unhideProduct(id, jwt.getTokenValue());
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/payouts")
	@PreAuthorize("hasRole('admin')")
	public PayoutReportResponse payouts(@AuthenticationPrincipal Jwt jwt) {
		return PayoutReportResponse.from(admin.payouts(jwt.getTokenValue()));
	}
}

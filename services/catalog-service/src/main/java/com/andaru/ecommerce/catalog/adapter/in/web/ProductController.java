package com.andaru.ecommerce.catalog.adapter.in.web;

import com.andaru.ecommerce.catalog.application.ProductService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/products", version = "1.0")
public class ProductController {

	private final ProductService products;

	public ProductController(ProductService products) {
		this.products = products;
	}

	@PostMapping
	@PreAuthorize("hasAnyRole('seller', 'admin')")
	public ResponseEntity<ProductResponse> create(
			@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateProductRequest request) {
		var created = products.create(request.name(), request.toSkus(), jwt.getSubject());
		return ResponseEntity.status(HttpStatus.CREATED).body(ProductResponse.from(created));
	}

	@PutMapping("/{id}")
	@PreAuthorize("hasAnyRole('seller', 'admin')")
	public ProductResponse rename(
			@AuthenticationPrincipal Jwt jwt,
			Authentication authentication,
			@PathVariable UUID id,
			@Valid @RequestBody RenameProductRequest request) {
		boolean admin = authentication.getAuthorities().stream()
				.anyMatch(authority -> "ROLE_admin".equals(authority.getAuthority()));
		return ProductResponse.from(products.rename(id, request.name(), jwt.getSubject(), admin));
	}

	@PostMapping("/{id}/hide")
	@PreAuthorize("hasRole('admin')")
	public ProductResponse hide(@PathVariable UUID id) {
		return ProductResponse.from(products.hide(id));
	}

	@PostMapping("/{id}/unhide")
	@PreAuthorize("hasRole('admin')")
	public ProductResponse unhide(@PathVariable UUID id) {
		return ProductResponse.from(products.unhide(id));
	}

	@GetMapping
	public ProductPageResponse list(
			@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
		var result = products.list(page, size);
		return new ProductPageResponse(
				result.items().stream().map(ProductResponse::from).toList(),
				result.page(),
				result.size(),
				result.totalElements());
	}

	@GetMapping("/sku/{code}")
	public ProductResponse getBySku(@PathVariable String code) {
		return ProductResponse.from(products.getBySku(code));
	}

	@GetMapping("/{id}")
	public ProductResponse get(@PathVariable UUID id) {
		return ProductResponse.from(products.get(id));
	}
}

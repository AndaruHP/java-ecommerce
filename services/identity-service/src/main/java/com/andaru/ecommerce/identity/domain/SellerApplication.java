package com.andaru.ecommerce.identity.domain;

import java.util.Objects;
import java.util.UUID;

public record SellerApplication(UUID id, SellerStatus status) {

	public SellerApplication {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(status, "status");
	}
}

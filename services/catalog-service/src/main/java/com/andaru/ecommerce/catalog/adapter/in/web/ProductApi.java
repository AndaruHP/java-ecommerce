package com.andaru.ecommerce.catalog.adapter.in.web;

import com.andaru.ecommerce.catalog.domain.Money;
import com.andaru.ecommerce.catalog.domain.Product;
import com.andaru.ecommerce.catalog.domain.Sku;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

record MoneyDto(
		@NotBlank @Pattern(regexp = "^[0-9]+(\\.[0-9]+)?$", message = "must be a non-negative decimal") String amount,
		@NotBlank @Size(min = 3, max = 3) String currency) {

	Money toDomain() {
		return Money.of(amount, currency);
	}

	static MoneyDto from(Money money) {
		return new MoneyDto(money.amount().toPlainString(), money.currency().getCurrencyCode());
	}
}

record SkuRequest(@NotBlank String code, @NotNull @Valid MoneyDto price) {

	Sku toDomain() {
		return new Sku(code, price.toDomain());
	}
}

record RenameProductRequest(@NotBlank String name) {}

record CreateProductRequest(@NotBlank String name, @NotEmpty List<@Valid SkuRequest> skus) {

	List<Sku> toSkus() {
		return skus.stream().map(SkuRequest::toDomain).toList();
	}
}

record SkuResponse(String code, MoneyDto price) {

	static SkuResponse from(Sku sku) {
		return new SkuResponse(sku.code(), MoneyDto.from(sku.price()));
	}
}

record ProductResponse(UUID id, String name, String sellerId, boolean hidden, List<SkuResponse> skus) {

	static ProductResponse from(Product product) {
		return new ProductResponse(
				product.id(),
				product.name(),
				product.sellerId(),
				product.hidden(),
				product.skus().stream().map(SkuResponse::from).toList());
	}
}

record ProductPageResponse(List<ProductResponse> items, int page, int size, long totalElements) {}

package com.andaru.ecommerce.catalog.adapter.in.web;

import com.andaru.ecommerce.catalog.domain.Money;
import com.andaru.ecommerce.catalog.domain.Product;
import com.andaru.ecommerce.catalog.domain.Sku;
import java.util.List;
import java.util.UUID;

record MoneyDto(String amount, String currency) {

	Money toDomain() {
		return Money.of(amount, currency);
	}

	static MoneyDto from(Money money) {
		return new MoneyDto(money.amount().toPlainString(), money.currency().getCurrencyCode());
	}
}

record SkuRequest(String code, MoneyDto price) {

	Sku toDomain() {
		return new Sku(code, price.toDomain());
	}
}

record CreateProductRequest(String name, List<SkuRequest> skus) {

	List<Sku> toSkus() {
		if (skus == null) {
			return List.of();
		}
		return skus.stream().map(SkuRequest::toDomain).toList();
	}
}

record SkuResponse(String code, MoneyDto price) {

	static SkuResponse from(Sku sku) {
		return new SkuResponse(sku.code(), MoneyDto.from(sku.price()));
	}
}

record ProductResponse(UUID id, String name, List<SkuResponse> skus) {

	static ProductResponse from(Product product) {
		return new ProductResponse(
				product.id(),
				product.name(),
				product.skus().stream().map(SkuResponse::from).toList());
	}
}

package com.andaru.ecommerce.catalog.adapter.out.persistence;

import com.andaru.ecommerce.catalog.domain.Money;
import com.andaru.ecommerce.catalog.domain.Product;
import com.andaru.ecommerce.catalog.domain.Sku;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("products")
record ProductDocument(@Id UUID id, String name, String sellerId, List<SkuDocument> skus, Boolean hidden) {

	static ProductDocument from(Product product) {
		return new ProductDocument(
				product.id(),
				product.name(),
				product.sellerId(),
				product.skus().stream().map(SkuDocument::from).toList(),
				product.hidden());
	}

	Product toDomain() {
		var owner = sellerId == null || sellerId.isBlank() ? "unknown" : sellerId;
		return new Product(id, name, skus.stream().map(SkuDocument::toDomain).toList(), owner, Boolean.TRUE.equals(hidden));
	}
}

record SkuDocument(String code, long amountMinor, String currency) {

	static SkuDocument from(Sku sku) {
		return new SkuDocument(
				sku.code(),
				sku.price().toMinorUnits(),
				sku.price().currency().getCurrencyCode());
	}

	Sku toDomain() {
		return new Sku(code, Money.ofMinor(amountMinor, Currency.getInstance(currency)));
	}
}

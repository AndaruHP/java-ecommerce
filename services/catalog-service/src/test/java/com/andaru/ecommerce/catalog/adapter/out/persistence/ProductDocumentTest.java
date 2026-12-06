package com.andaru.ecommerce.catalog.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.andaru.ecommerce.catalog.domain.Money;
import com.andaru.ecommerce.catalog.domain.Product;
import com.andaru.ecommerce.catalog.domain.Sku;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProductDocumentTest {

	@Test
	void roundTripsDomainIncludingMinorUnits() {
		var product = new Product(
				UUID.fromString("11111111-1111-1111-1111-111111111111"),
				"Ceramic mug",
				List.of(new Sku("MUG-RED", Money.of("25000.00", "IDR"))),
				"sub-bob");

		ProductDocument document = ProductDocument.from(product);

		assertEquals(2_500_000L, document.skus().getFirst().amountMinor());
		assertEquals("IDR", document.skus().getFirst().currency());

		Product restored = document.toDomain();
		assertEquals(product.id(), restored.id());
		assertEquals(product.name(), restored.name());
		assertEquals("sub-bob", restored.sellerId());
		assertEquals(product.skus().getFirst().code(), restored.skus().getFirst().code());
		assertEquals(product.skus().getFirst().price(), restored.skus().getFirst().price());
	}
}

package com.andaru.ecommerce.catalog.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ProductTest {

	private static Sku sku(String code, String amount) {
		return new Sku(code, Money.of(amount, "IDR"));
	}

	@Test
	void createsProductWithSku() {
		Product product = new Product(UUID.randomUUID(), " Ceramic mug ", List.of(sku("MUG-RED", "25000.00")), "sub-bob");
		assertEquals("Ceramic mug", product.name());
		assertEquals("sub-bob", product.sellerId());
		assertEquals(1, product.skus().size());
		assertEquals("MUG-RED", product.skus().getFirst().code());
	}

	@Test
	void rejectsBlankName() {
		assertThrows(IllegalArgumentException.class,
				() -> new Product(UUID.randomUUID(), "  ", List.of(sku("MUG-RED", "25000.00")), "sub-bob"));
	}

	@Test
	void rejectsEmptySkus() {
		assertThrows(IllegalArgumentException.class,
				() -> new Product(UUID.randomUUID(), "Mug", List.of(), "sub-bob"));
	}

	@Test
	void rejectsDuplicateSkuCodes() {
		assertThrows(IllegalArgumentException.class,
				() -> new Product(UUID.randomUUID(), "Mug", List.of(sku("MUG-RED", "25000.00"), sku("MUG-RED", "30000.00")), "sub-bob"));
	}

	@Test
	void rejectsBlankSellerId() {
		assertThrows(IllegalArgumentException.class,
				() -> new Product(UUID.randomUUID(), "Mug", List.of(sku("MUG-RED", "25000.00")), "  "));
	}

	@Test
	void rejectsZeroPrice() {
		assertThrows(IllegalArgumentException.class, () -> sku("MUG-RED", "0.00"));
	}

	@Test
	void rejectsNegativePrice() {
		assertThrows(IllegalArgumentException.class, () -> sku("MUG-RED", "-1.00"));
	}

	@Test
	void hideMarksProductHidden() {
		var original = new Product(UUID.randomUUID(), "Mug", List.of(sku("MUG-RED", "25000.00")), "sub-bob");
		assertEquals(false, original.hidden());
		assertEquals(true, original.hide().hidden());
	}

	@Test
	void renameKeepsIdSellerAndSkus() {
		var id = UUID.randomUUID();
		var original = new Product(id, "Mug", List.of(sku("MUG-RED", "25000.00")), "sub-bob");
		var renamed = original.rename("Big mug");
		assertEquals(id, renamed.id());
		assertEquals("Big mug", renamed.name());
		assertEquals("sub-bob", renamed.sellerId());
		assertEquals("MUG-RED", renamed.skus().getFirst().code());
	}
}

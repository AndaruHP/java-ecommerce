package com.andaru.ecommerce.search.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class IndexedProductTest {

	@Test
	void matchesNameOrSkuIgnoreCase() {
		var product = new IndexedProduct(UUID.randomUUID(), "Ceramic mug", "sub-bob", List.of("MUG-RED"));
		assertTrue(product.matches("MUG"));
		assertTrue(product.matches("ceramic"));
		assertFalse(product.matches("tea"));
		assertTrue(product.matches(""));
	}
}

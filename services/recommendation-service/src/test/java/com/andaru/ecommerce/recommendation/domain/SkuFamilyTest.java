package com.andaru.ecommerce.recommendation.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SkuFamilyTest {

	@Test
	void usesTextBeforeLastDash() {
		assertEquals("MUG", SkuFamily.of("MUG-RED"));
		assertEquals("MUG-XL", SkuFamily.of("MUG-XL-RED"));
		assertEquals("TEA", SkuFamily.of("TEA"));
	}

	@Test
	void rejectsBlank() {
		assertThrows(IllegalArgumentException.class, () -> SkuFamily.of("  "));
	}
}

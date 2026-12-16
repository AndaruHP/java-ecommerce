package com.andaru.ecommerce.shipping.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RateTest {

	@Test
	void storesQuote() {
		var rate = new Rate("JNE", "REG", 15_000, "IDR", 3);
		assertEquals("JNE", rate.courier());
		assertEquals(15_000, rate.amount());
	}

	@Test
	void rejectsBlankCourier() {
		assertThrows(IllegalArgumentException.class, () -> new Rate(" ", "REG", 1, "IDR", 1));
	}
}

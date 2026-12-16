package com.andaru.ecommerce.inventory.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class StockItemTest {

	@Test
	void reserveDecreasesAvailable() {
		var item = new StockItem("MUG-RED", 10);
		item.reserve(3);
		assertEquals(7, item.available());
	}

	@Test
	void reserveExactAvailableLeavesZero() {
		var item = new StockItem("MUG-RED", 2);
		item.reserve(2);
		assertEquals(0, item.available());
	}

	@Test
	void reserveMoreThanAvailableThrows() {
		var item = new StockItem("MUG-RED", 2);
		assertThrows(InsufficientStockException.class, () -> item.reserve(3));
		assertEquals(2, item.available());
	}

	@Test
	void reserveZeroThrows() {
		assertThrows(IllegalArgumentException.class, () -> new StockItem("MUG-RED", 2).reserve(0));
	}

	@Test
	void releaseIncreasesAvailable() {
		var item = new StockItem("MUG-RED", 7);
		item.release(3);
		assertEquals(10, item.available());
	}

	@Test
	void releaseZeroThrows() {
		assertThrows(IllegalArgumentException.class, () -> new StockItem("MUG-RED", 2).release(0));
	}

	@Test
	void rejectsBlankSku() {
		assertThrows(IllegalArgumentException.class, () -> new StockItem("  ", 1));
	}

	@Test
	void rejectsNegativeAvailable() {
		assertThrows(IllegalArgumentException.class, () -> new StockItem("MUG-RED", -1));
	}
}

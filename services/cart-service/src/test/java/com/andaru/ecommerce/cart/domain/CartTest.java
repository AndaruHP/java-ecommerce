package com.andaru.ecommerce.cart.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CartTest {

	@Test
	void addMergesQuantityForTheSameSku() {
		var cart = Cart.empty("sub-alice").add("MUG-RED", 1, "sub-bob").add("MUG-RED", 2, "sub-bob");
		assertEquals("sub-bob", cart.sellerId());
		assertEquals(1, cart.items().size());
		assertEquals(3, cart.items().getFirst().quantity());
	}

	@Test
	void addRejectsASecondSeller() {
		var cart = Cart.empty("sub-alice").add("MUG-RED", 1, "sub-bob");
		assertThrows(MixedSellerException.class, () -> cart.add("TEA-GREEN", 1, "sub-carol"));
	}

	@Test
	void addAllowsAnotherSkuFromTheSameSeller() {
		var cart = Cart.empty("sub-alice").add("MUG-RED", 1, "sub-bob").add("TEA-GREEN", 1, "sub-bob");
		assertEquals(2, cart.items().size());
	}

	@Test
	void removeLastItemClearsSeller() {
		var cart = Cart.empty("sub-alice").add("MUG-RED", 1, "sub-bob").remove("MUG-RED");
		assertNull(cart.sellerId());
		assertEquals(0, cart.items().size());
	}
}

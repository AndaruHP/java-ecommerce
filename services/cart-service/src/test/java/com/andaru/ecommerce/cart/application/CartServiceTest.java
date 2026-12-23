package com.andaru.ecommerce.cart.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.andaru.ecommerce.cart.application.port.CartRepository;
import com.andaru.ecommerce.cart.application.port.CatalogClient;
import com.andaru.ecommerce.cart.domain.Cart;
import com.andaru.ecommerce.cart.domain.MixedSellerException;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CartServiceTest {

	@Test
	void addLooksUpSellerThenPersists() {
		var store = new MemoryCarts();
		var catalog = mock(CatalogClient.class);
		when(catalog.findBySku("MUG-RED")).thenReturn(new CatalogClient.Product("sub-bob", "75000.00", "IDR"));
		var carts = new CartService(store, catalog);

		var cart = carts.add("sub-alice", "MUG-RED", 2);

		assertEquals("sub-bob", cart.sellerId());
		assertEquals(2, store.find("sub-alice").items().getFirst().quantity());
	}

	@Test
	void addRejectsMixedSellers() {
		var store = new MemoryCarts();
		store.save(Cart.empty("sub-alice").add("MUG-RED", 1, "sub-bob"));
		var catalog = mock(CatalogClient.class);
		when(catalog.findBySku("TEA-GREEN")).thenReturn(new CatalogClient.Product("sub-carol", "40000.00", "IDR"));
		var carts = new CartService(store, catalog);

		assertThrows(MixedSellerException.class, () -> carts.add("sub-alice", "TEA-GREEN", 1));
	}

	private static final class MemoryCarts implements CartRepository {
		private final Map<String, Cart> byOwner = new HashMap<>();

		@Override
		public Cart find(String ownerId) {
			return byOwner.getOrDefault(ownerId, Cart.empty(ownerId));
		}

		@Override
		public void save(Cart cart) {
			byOwner.put(cart.ownerId(), cart);
		}

		@Override
		public void delete(String ownerId) {
			byOwner.remove(ownerId);
		}
	}
}

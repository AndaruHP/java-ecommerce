package com.andaru.ecommerce.cart.application;

import com.andaru.ecommerce.cart.application.port.CartRepository;
import com.andaru.ecommerce.cart.application.port.CatalogClient;
import com.andaru.ecommerce.cart.domain.Cart;
import org.springframework.stereotype.Service;

@Service
public class CartService {

	private final CartRepository carts;
	private final CatalogClient catalog;

	public CartService(CartRepository carts, CatalogClient catalog) {
		this.carts = carts;
		this.catalog = catalog;
	}

	public Cart get(String ownerId) {
		return carts.find(ownerId);
	}

	public Cart add(String ownerId, String sku, int quantity) {
		var product = catalog.findBySku(sku);
		var updated = carts.find(ownerId).add(sku, quantity, product.sellerId(), product.unitAmount(), product.currency());
		carts.save(updated);
		return updated;
	}

	public Cart remove(String ownerId, String sku) {
		var updated = carts.find(ownerId).remove(sku);
		if (updated.items().isEmpty()) {
			carts.delete(ownerId);
		} else {
			carts.save(updated);
		}
		return updated;
	}

	public Cart clear(String ownerId) {
		carts.delete(ownerId);
		return Cart.empty(ownerId);
	}
}

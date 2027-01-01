package com.andaru.ecommerce.cart.adapter.out.persistence;

import com.andaru.ecommerce.cart.domain.Cart;
import com.andaru.ecommerce.cart.domain.CartItem;
import java.math.BigDecimal;
import java.util.ArrayList;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JpaCartStore {

	private final CartJpa carts;
	private final CartItemJpa items;

	public JpaCartStore(CartJpa carts, CartItemJpa items) {
		this.carts = carts;
		this.items = items;
	}

	@Transactional(readOnly = true)
	public Cart find(String ownerId) {
		var cart = carts.findById(ownerId).orElse(null);
		if (cart == null) {
			return Cart.empty(ownerId);
		}
		var lines = new ArrayList<CartItem>();
		for (var item : items.findByIdOwnerId(ownerId)) {
			lines.add(new CartItem(
					item.id().sku(),
					item.quantity(),
					item.unitAmount().toPlainString(),
					item.currency()));
		}
		if (lines.isEmpty()) {
			return Cart.empty(ownerId);
		}
		return new Cart(ownerId, cart.sellerId(), lines);
	}

	@Transactional
	public void save(Cart cart) {
		delete(cart.ownerId());
		if (cart.items().isEmpty()) {
			return;
		}
		carts.save(new CartEntity(cart.ownerId(), cart.sellerId()));
		carts.flush();
		for (var item : cart.items()) {
			items.save(new CartItemEntity(
					cart.ownerId(),
					item.sku(),
					item.quantity(),
					new BigDecimal(item.unitAmount()),
					item.currency()));
		}
	}

	@Transactional
	public void delete(String ownerId) {
		items.deleteByIdOwnerId(ownerId);
		carts.deleteById(ownerId);
	}
}

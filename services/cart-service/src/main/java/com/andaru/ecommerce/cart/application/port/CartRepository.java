package com.andaru.ecommerce.cart.application.port;

import com.andaru.ecommerce.cart.domain.Cart;

public interface CartRepository {

	Cart find(String ownerId);

	void save(Cart cart);

	void delete(String ownerId);
}

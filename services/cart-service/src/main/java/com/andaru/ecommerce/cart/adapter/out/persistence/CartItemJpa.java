package com.andaru.ecommerce.cart.adapter.out.persistence;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface CartItemJpa extends JpaRepository<CartItemEntity, CartItemId> {

	List<CartItemEntity> findByIdOwnerId(String ownerId);

	void deleteByIdOwnerId(String ownerId);
}

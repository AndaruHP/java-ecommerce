package com.andaru.ecommerce.cart.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface CartJpa extends JpaRepository<CartEntity, String> {}

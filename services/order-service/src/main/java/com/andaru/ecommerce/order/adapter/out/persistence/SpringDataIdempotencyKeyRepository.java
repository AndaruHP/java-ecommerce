package com.andaru.ecommerce.order.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataIdempotencyKeyRepository extends JpaRepository<IdempotencyKeyEntity, String> {}

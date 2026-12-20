package com.andaru.ecommerce.review.adapter.out.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataPurchaseRepository extends JpaRepository<PurchaseEntity, UUID> {}

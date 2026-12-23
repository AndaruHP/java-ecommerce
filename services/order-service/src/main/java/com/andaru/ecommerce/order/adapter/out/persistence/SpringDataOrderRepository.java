package com.andaru.ecommerce.order.adapter.out.persistence;

import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataOrderRepository extends JpaRepository<OrderEntity, UUID> {

	List<OrderEntity> findByBuyerIdOrderByIdDesc(String buyerId);

	List<OrderEntity> findBySellerIdOrderByIdDesc(String sellerId);
}

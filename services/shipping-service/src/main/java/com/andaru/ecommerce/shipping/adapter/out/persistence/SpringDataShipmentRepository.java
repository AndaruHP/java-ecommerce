package com.andaru.ecommerce.shipping.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataShipmentRepository extends JpaRepository<ShipmentEntity, UUID> {

	Optional<ShipmentEntity> findByOrderId(UUID orderId);
}

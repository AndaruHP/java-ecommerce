package com.andaru.ecommerce.notification.adapter.out.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataDeliveryRepository extends JpaRepository<DeliveryEntity, UUID> {}

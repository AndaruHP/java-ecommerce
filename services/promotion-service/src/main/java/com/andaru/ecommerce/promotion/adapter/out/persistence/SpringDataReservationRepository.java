package com.andaru.ecommerce.promotion.adapter.out.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataReservationRepository extends JpaRepository<ReservationEntity, UUID> {}

package com.andaru.ecommerce.inventory.adapter.out.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataInboxRepository extends JpaRepository<InboxEntity, UUID> {}

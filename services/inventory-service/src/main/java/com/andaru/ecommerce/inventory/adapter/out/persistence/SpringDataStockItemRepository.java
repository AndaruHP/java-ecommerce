package com.andaru.ecommerce.inventory.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataStockItemRepository extends JpaRepository<StockItemEntity, String> {}

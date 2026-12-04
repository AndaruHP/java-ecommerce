package com.andaru.ecommerce.inventory.adapter.out.persistence;

import com.andaru.ecommerce.inventory.application.port.StockRepository;
import com.andaru.ecommerce.inventory.domain.StockItem;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
class JpaStockRepository implements StockRepository {

	private final SpringDataStockItemRepository spring;

	JpaStockRepository(SpringDataStockItemRepository spring) {
		this.spring = spring;
	}

	@Override
	public StockItem save(StockItem item) {
		var entity = spring.findById(item.sku()).orElseGet(() -> StockItemEntity.from(item));
		entity.replaceAvailable(item.available());
		return spring.save(entity).toDomain();
	}

	@Override
	public Optional<StockItem> findBySku(String sku) {
		return spring.findById(sku).map(StockItemEntity::toDomain);
	}
}

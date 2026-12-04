package com.andaru.ecommerce.inventory.application.port;

import com.andaru.ecommerce.inventory.domain.StockItem;
import java.util.Optional;

public interface StockRepository {

	StockItem save(StockItem item);

	Optional<StockItem> findBySku(String sku);
}

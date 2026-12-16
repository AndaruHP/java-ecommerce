package com.andaru.ecommerce.catalog.application.port;

import com.andaru.ecommerce.catalog.domain.Product;
import java.util.Optional;
import java.util.UUID;

public interface ProductCache {

	Optional<Product> findById(UUID id);

	Optional<Product> findBySku(String sku);

	void put(Product product);

	void evict(Product product);
}

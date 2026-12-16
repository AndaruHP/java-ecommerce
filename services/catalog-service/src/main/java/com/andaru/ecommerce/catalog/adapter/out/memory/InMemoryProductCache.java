package com.andaru.ecommerce.catalog.adapter.out.memory;

import com.andaru.ecommerce.catalog.application.port.ProductCache;
import com.andaru.ecommerce.catalog.domain.Product;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "catalog.cache.redis", havingValue = "false")
class InMemoryProductCache implements ProductCache {

	private final ConcurrentHashMap<UUID, Product> byId = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<String, UUID> bySku = new ConcurrentHashMap<>();

	@Override
	public Optional<Product> findById(UUID id) {
		return Optional.ofNullable(byId.get(id));
	}

	@Override
	public Optional<Product> findBySku(String sku) {
		var id = bySku.get(sku);
		return id == null ? Optional.empty() : findById(id);
	}

	@Override
	public void put(Product product) {
		byId.put(product.id(), product);
		for (var sku : product.skus()) {
			bySku.put(sku.code(), product.id());
		}
	}

	@Override
	public void evict(Product product) {
		byId.remove(product.id());
		for (var sku : product.skus()) {
			bySku.remove(sku.code());
		}
	}
}

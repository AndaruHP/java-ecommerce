package com.andaru.ecommerce.catalog.adapter.out.memory;

import com.andaru.ecommerce.catalog.application.port.ProductRepository;
import com.andaru.ecommerce.catalog.domain.Product;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryProductRepository implements ProductRepository {

	private final ConcurrentHashMap<UUID, Product> store = new ConcurrentHashMap<>();

	@Override
	public Product save(Product product) {
		store.put(product.id(), product);
		return product;
	}

	@Override
	public Optional<Product> findById(UUID id) {
		return Optional.ofNullable(store.get(id));
	}
}

package com.andaru.ecommerce.catalog.application;

import com.andaru.ecommerce.catalog.application.port.ProductRepository;
import com.andaru.ecommerce.catalog.domain.Product;
import com.andaru.ecommerce.catalog.domain.Sku;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

	private final ProductRepository products;

	public ProductService(ProductRepository products) {
		this.products = products;
	}

	public Product create(String name, List<Sku> skus) {
		return products.save(new Product(UUID.randomUUID(), name, skus));
	}

	public Product get(UUID id) {
		return products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
	}
}

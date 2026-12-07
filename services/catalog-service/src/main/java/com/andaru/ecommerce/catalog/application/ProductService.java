package com.andaru.ecommerce.catalog.application;

import com.andaru.ecommerce.catalog.application.port.ProductRepository;
import com.andaru.ecommerce.catalog.domain.Product;
import com.andaru.ecommerce.catalog.domain.Sku;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

	private static final int MAX_PAGE_SIZE = 100;

	private final ProductRepository products;

	public ProductService(ProductRepository products) {
		this.products = products;
	}

	public Product create(String name, List<Sku> skus, String sellerId) {
		return products.save(new Product(UUID.randomUUID(), name, skus, sellerId));
	}

	public Product get(UUID id) {
		return products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
	}

	public Product getBySku(String sku) {
		return products.findBySku(sku).orElseThrow(() -> new ProductNotFoundException(sku));
	}

	public PagedProducts list(int page, int size) {
		if (page < 0) {
			throw new IllegalArgumentException("page must be >= 0");
		}
		if (size < 1 || size > MAX_PAGE_SIZE) {
			throw new IllegalArgumentException("size must be between 1 and " + MAX_PAGE_SIZE);
		}
		return products.findPage(page, size);
	}
}

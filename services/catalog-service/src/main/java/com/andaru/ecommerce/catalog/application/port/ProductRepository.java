package com.andaru.ecommerce.catalog.application.port;

import com.andaru.ecommerce.catalog.application.PagedProducts;
import com.andaru.ecommerce.catalog.domain.Product;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {

	Product save(Product product);

	Optional<Product> findById(UUID id);

	Optional<Product> findBySku(String sku);

	PagedProducts findPage(int page, int size);
}

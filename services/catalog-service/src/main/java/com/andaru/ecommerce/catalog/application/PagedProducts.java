package com.andaru.ecommerce.catalog.application;

import com.andaru.ecommerce.catalog.domain.Product;
import java.util.List;

public record PagedProducts(List<Product> items, int page, int size, long totalElements) {}

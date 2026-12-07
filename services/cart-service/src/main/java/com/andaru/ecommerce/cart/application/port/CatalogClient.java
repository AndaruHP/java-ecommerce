package com.andaru.ecommerce.cart.application.port;

public interface CatalogClient {

	record Product(String sellerId) {}

	Product findBySku(String sku);
}

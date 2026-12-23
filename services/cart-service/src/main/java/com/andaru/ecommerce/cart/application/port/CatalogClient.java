package com.andaru.ecommerce.cart.application.port;

public interface CatalogClient {

	record Product(String sellerId, String unitAmount, String currency) {}

	Product findBySku(String sku);
}

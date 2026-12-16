package com.andaru.ecommerce.order.application.port;

public interface InventoryClient {

	void reserve(String sku, int quantity);

	void release(String sku, int quantity);
}

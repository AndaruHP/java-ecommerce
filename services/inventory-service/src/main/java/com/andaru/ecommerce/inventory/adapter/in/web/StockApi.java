package com.andaru.ecommerce.inventory.adapter.in.web;

import com.andaru.ecommerce.inventory.domain.StockItem;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

record UpsertStockRequest(@NotNull @Min(0) Integer available) {}

record ReserveRequest(@NotNull @Min(1) Integer quantity) {}

record StockResponse(String sku, int available) {

	static StockResponse from(StockItem item) {
		return new StockResponse(item.sku(), item.available());
	}
}

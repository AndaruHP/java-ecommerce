package com.andaru.ecommerce.inventory.adapter.out.persistence;

import com.andaru.ecommerce.inventory.domain.StockItem;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "stock_items")
class StockItemEntity {

	@Id
	@Column(nullable = false, length = 64)
	private String sku;

	@Column(nullable = false)
	private int available;

	protected StockItemEntity() {}

	private StockItemEntity(String sku, int available) {
		this.sku = sku;
		this.available = available;
	}

	static StockItemEntity from(StockItem item) {
		return new StockItemEntity(item.sku(), item.available());
	}

	StockItem toDomain() {
		return new StockItem(sku, available);
	}
}

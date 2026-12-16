package com.andaru.ecommerce.inventory.application;

import com.andaru.ecommerce.inventory.application.port.StockRepository;
import com.andaru.ecommerce.inventory.domain.StockItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

	private final StockRepository stocks;

	public StockService(StockRepository stocks) {
		this.stocks = stocks;
	}

	@Transactional
	public StockItem upsert(String sku, int available) {
		return stocks.save(new StockItem(sku, available));
	}

	@Transactional(readOnly = true)
	public StockItem get(String sku) {
		return stocks.findBySku(sku).orElseThrow(() -> new StockNotFoundException(sku));
	}

	@Transactional
	public StockItem reserve(String sku, int quantity) {
		var item = get(sku);
		item.reserve(quantity);
		return stocks.save(item);
	}

	@Transactional
	public StockItem release(String sku, int quantity) {
		var item = get(sku);
		item.release(quantity);
		return stocks.save(item);
	}
}

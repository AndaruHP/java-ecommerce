package com.andaru.ecommerce.inventory.adapter.in.web;

import com.andaru.ecommerce.inventory.application.StockService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/{version}/stock", version = "1.0")
public class StockController {

	private final StockService stock;

	public StockController(StockService stock) {
		this.stock = stock;
	}

	@PutMapping("/{sku}")
	@PreAuthorize("hasAnyRole('seller', 'admin')")
	public StockResponse upsert(@PathVariable String sku, @Valid @RequestBody UpsertStockRequest request) {
		return StockResponse.from(stock.upsert(sku, request.available()));
	}

	@GetMapping("/{sku}")
	@PreAuthorize("hasAnyRole('seller', 'admin')")
	public StockResponse get(@PathVariable String sku) {
		return StockResponse.from(stock.get(sku));
	}

	@PostMapping("/{sku}/reserve")
	@PreAuthorize("hasRole('service')")
	public StockResponse reserve(@PathVariable String sku, @Valid @RequestBody ReserveRequest request) {
		return StockResponse.from(stock.reserve(sku, request.quantity()));
	}

	@PostMapping("/{sku}/release")
	@PreAuthorize("hasRole('service')")
	public StockResponse release(@PathVariable String sku, @Valid @RequestBody ReserveRequest request) {
		return StockResponse.from(stock.release(sku, request.quantity()));
	}
}

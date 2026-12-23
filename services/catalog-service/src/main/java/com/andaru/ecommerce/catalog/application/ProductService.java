package com.andaru.ecommerce.catalog.application;

import com.andaru.ecommerce.catalog.application.port.ProductCache;
import com.andaru.ecommerce.catalog.application.port.ProductEvents;
import com.andaru.ecommerce.catalog.application.port.ProductRepository;
import com.andaru.ecommerce.catalog.domain.Product;
import com.andaru.ecommerce.catalog.domain.Sku;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

	private final ProductRepository products;
	private final ProductCache cache;
	private final ProductEvents events;

	public ProductService(ProductRepository products, ProductCache cache, ProductEvents events) {
		this.products = products;
		this.cache = cache;
		this.events = events;
	}

	public Product create(String name, List<Sku> skus, String sellerId) {
		var created = products.save(new Product(UUID.randomUUID(), name, skus, sellerId));
		cache.evict(created);
		events.changed(created);
		return created;
	}

	public Product rename(UUID id, String name, String actorId, boolean admin) {
		var current = products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
		if (!admin && !current.sellerId().equals(actorId)) {
			throw new ProductForbiddenException(id);
		}
		var renamed = products.save(current.rename(name));
		cache.evict(current);
		cache.evict(renamed);
		events.changed(renamed);
		return renamed;
	}

	public Product hide(UUID id) {
		var current = products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
		var hidden = products.save(current.hide());
		cache.evict(current);
		cache.evict(hidden);
		events.changed(hidden);
		return hidden;
	}

	public Product unhide(UUID id) {
		var current = products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
		var visible = products.save(current.unhide());
		cache.evict(current);
		cache.evict(visible);
		events.changed(visible);
		return visible;
	}

	public Product get(UUID id) {
		var found = cache.findById(id).orElseGet(() -> {
			var loaded = products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
			cache.put(loaded);
			return loaded;
		});
		if (found.hidden()) {
			throw new ProductNotFoundException(id);
		}
		return found;
	}

	public Product getBySku(String sku) {
		var found = cache.findBySku(sku).orElseGet(() -> {
			var loaded = products.findBySku(sku).orElseThrow(() -> new ProductNotFoundException(sku));
			cache.put(loaded);
			return loaded;
		});
		if (found.hidden()) {
			throw new ProductNotFoundException(sku);
		}
		return found;
	}

	public PagedProducts list(int page, int size) {
		return products.findPage(page, size);
	}
}

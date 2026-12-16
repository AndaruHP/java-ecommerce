package com.andaru.ecommerce.catalog.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.andaru.ecommerce.catalog.application.port.ProductCache;
import com.andaru.ecommerce.catalog.application.port.ProductRepository;
import com.andaru.ecommerce.catalog.domain.Money;
import com.andaru.ecommerce.catalog.domain.Product;
import com.andaru.ecommerce.catalog.domain.Sku;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ProductServiceTest {

	@Test
	void getFillsCacheOnMissThenHits() {
		var repo = new MapProducts();
		var cache = new MapCache();
		var service = new ProductService(repo, cache, product -> {});
		var created = service.create("Mug", List.of(sku("MUG-RED")), "sub-bob");

		assertEquals(0, repo.reads.get());
		assertEquals("Mug", service.get(created.id()).name());
		assertEquals(1, repo.reads.get());
		assertEquals("Mug", service.get(created.id()).name());
		assertEquals(1, repo.reads.get());
		assertEquals("Mug", service.getBySku("MUG-RED").name());
		assertEquals(1, repo.reads.get());
	}

	@Test
	void renameEvictsSoNextGetIsAMiss() {
		var repo = new MapProducts();
		var cache = new MapCache();
		var service = new ProductService(repo, cache, product -> {});
		var created = service.create("Mug", List.of(sku("MUG-RED")), "sub-bob");
		service.get(created.id());
		service.rename(created.id(), "Big mug", "sub-bob", false);
		int afterRename = repo.reads.get();
		assertEquals("Big mug", service.get(created.id()).name());
		assertEquals(afterRename + 1, repo.reads.get());
	}

	@Test
	void hideMakesPublicGetNotFound() {
		var service = new ProductService(new MapProducts(), new MapCache(), product -> {});
		var created = service.create("Mug", List.of(sku("MUG-RED")), "sub-bob");
		assertEquals(true, service.hide(created.id()).hidden());
		assertThrows(ProductNotFoundException.class, () -> service.get(created.id()));
	}

	@Test
	void renameBySomeoneElseIsForbidden() {
		var service = new ProductService(new MapProducts(), new MapCache(), product -> {});
		var created = service.create("Mug", List.of(sku("MUG-RED")), "sub-bob");
		assertThrows(
				ProductForbiddenException.class,
				() -> service.rename(created.id(), "Stolen", "sub-alice", false));
		assertEquals("Mug", service.get(created.id()).name());
		assertEquals("Admin name", service.rename(created.id(), "Admin name", "sub-alice", true).name());
	}

	private static Sku sku(String code) {
		return new Sku(code, Money.of("25000.00", "IDR"));
	}

	static final class MapProducts implements ProductRepository {

		private final ConcurrentHashMap<UUID, Product> byId = new ConcurrentHashMap<>();
		final AtomicInteger reads = new AtomicInteger();

		@Override
		public Product save(Product product) {
			byId.put(product.id(), product);
			return product;
		}

		@Override
		public Optional<Product> findById(UUID id) {
			reads.incrementAndGet();
			return Optional.ofNullable(byId.get(id));
		}

		@Override
		public Optional<Product> findBySku(String sku) {
			reads.incrementAndGet();
			return byId.values().stream()
					.filter(product -> product.skus().stream().anyMatch(item -> item.code().equals(sku)))
					.findFirst();
		}

		@Override
		public PagedProducts findPage(int page, int size) {
			return new PagedProducts(List.of(), page, size, 0);
		}
	}

	static final class MapCache implements ProductCache {

		private final ConcurrentHashMap<UUID, Product> byId = new ConcurrentHashMap<>();
		private final ConcurrentHashMap<String, UUID> bySku = new ConcurrentHashMap<>();

		@Override
		public Optional<Product> findById(UUID id) {
			return Optional.ofNullable(byId.get(id));
		}

		@Override
		public Optional<Product> findBySku(String sku) {
			var id = bySku.get(sku);
			return id == null ? Optional.empty() : findById(id);
		}

		@Override
		public void put(Product product) {
			byId.put(product.id(), product);
			for (var sku : product.skus()) {
				bySku.put(sku.code(), product.id());
			}
		}

		@Override
		public void evict(Product product) {
			byId.remove(product.id());
			for (var sku : product.skus()) {
				bySku.remove(sku.code());
			}
		}
	}
}

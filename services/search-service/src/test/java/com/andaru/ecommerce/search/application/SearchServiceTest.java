package com.andaru.ecommerce.search.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.andaru.ecommerce.search.application.port.ProductIndex;
import com.andaru.ecommerce.search.domain.IndexedProduct;
import com.andaru.ecommerce.search.domain.SearchPage;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class SearchServiceTest {

	@Test
	void fullTextAndSellerFacet() {
		var service = new SearchService(new MapIndex());
		var mug = UUID.fromString("00000000-0000-4000-8000-000000000001");
		var tea = UUID.fromString("00000000-0000-4000-8000-000000000002");
		service.accept(mug, "Ceramic mug", "sub-bob", List.of("MUG-RED"));
		service.accept(tea, "Tea tin", "sub-alice", List.of("TEA-TIN"));

		var mugs = service.search("mug", null);
		assertEquals(1, mugs.items().size());
		assertEquals("Ceramic mug", mugs.items().getFirst().name());
		assertEquals("sub-bob", mugs.sellers().getFirst().value());
		assertEquals(1, mugs.sellers().getFirst().count());

		var bob = service.search(null, "sub-bob");
		assertEquals(1, bob.items().size());
		assertEquals("MUG-RED", bob.items().getFirst().skus().getFirst());
	}

	@Test
	void hiddenProductsAreDropped() {
		var service = new SearchService(new MapIndex());
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		service.accept(id, "Ceramic mug", "sub-bob", List.of("MUG-RED"), true);
		assertEquals(0, service.search("mug", null).items().size());
	}

	@Test
	void renameReplacesTheDocument() {
		var service = new SearchService(new MapIndex());
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		service.accept(id, "Mug", "sub-bob", List.of("MUG-RED"));
		service.accept(id, "Big mug", "sub-bob", List.of("MUG-RED"));
		assertEquals("Big mug", service.search("big", null).items().getFirst().name());
		assertEquals(0, service.search("ceramic", null).items().size());
	}

	static final class MapIndex implements ProductIndex {

		private final ConcurrentHashMap<UUID, IndexedProduct> byId = new ConcurrentHashMap<>();

		@Override
		public void put(IndexedProduct product) {
			byId.put(product.id(), product);
		}

		@Override
		public SearchPage search(String query, String sellerId) {
			var matched = byId.values().stream()
					.filter(product -> sellerId == null || sellerId.isBlank() || product.sellerId().equals(sellerId))
					.filter(product -> product.matches(query))
					.sorted(Comparator.comparing(IndexedProduct::name))
					.toList();
			var sellers = matched.stream()
					.collect(Collectors.groupingBy(IndexedProduct::sellerId, Collectors.counting()))
					.entrySet()
					.stream()
					.map(entry -> new SearchPage.Facet(entry.getKey(), entry.getValue()))
					.toList();
			return new SearchPage(matched, sellers);
		}
	}
}

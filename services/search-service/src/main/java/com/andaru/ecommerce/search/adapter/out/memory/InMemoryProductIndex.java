package com.andaru.ecommerce.search.adapter.out.memory;

import com.andaru.ecommerce.search.application.port.ProductIndex;
import com.andaru.ecommerce.search.domain.IndexedProduct;
import com.andaru.ecommerce.search.domain.SearchPage;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "search.index.opensearch", havingValue = "false")
class InMemoryProductIndex implements ProductIndex {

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
				.sorted(Comparator.comparing(SearchPage.Facet::value))
				.toList();
		return new SearchPage(matched, sellers);
	}
}

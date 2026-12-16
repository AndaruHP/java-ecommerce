package com.andaru.ecommerce.search.adapter.in.web;

import com.andaru.ecommerce.search.domain.IndexedProduct;
import com.andaru.ecommerce.search.domain.SearchPage;
import java.util.List;
import java.util.UUID;

record SearchResponse(List<Hit> items, List<FacetView> sellers) {

	static SearchResponse from(SearchPage page) {
		return new SearchResponse(
				page.items().stream().map(Hit::from).toList(),
				page.sellers().stream().map(facet -> new FacetView(facet.value(), facet.count())).toList());
	}
}

record Hit(UUID id, String name, String sellerId, List<String> skus) {

	static Hit from(IndexedProduct product) {
		return new Hit(product.id(), product.name(), product.sellerId(), product.skus());
	}
}

record FacetView(String value, long count) {}

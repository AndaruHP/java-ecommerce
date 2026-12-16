package com.andaru.ecommerce.search.domain;

import java.util.List;

public record SearchPage(List<IndexedProduct> items, List<Facet> sellers) {

	public record Facet(String value, long count) {}

	public static SearchPage empty() {
		return new SearchPage(List.of(), List.of());
	}
}

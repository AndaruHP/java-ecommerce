package com.andaru.ecommerce.search.application;

import com.andaru.ecommerce.search.application.port.ProductIndex;
import com.andaru.ecommerce.search.domain.IndexedProduct;
import com.andaru.ecommerce.search.domain.SearchPage;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class SearchService {

	private final ProductIndex index;

	public SearchService(ProductIndex index) {
		this.index = index;
	}

	public void accept(UUID id, String name, String sellerId, List<String> skus) {
		accept(id, name, sellerId, skus, false);
	}

	public void accept(UUID id, String name, String sellerId, List<String> skus, boolean hidden) {
		index.put(new IndexedProduct(id, name, sellerId, skus, hidden));
	}

	public SearchPage search(String query, String sellerId) {
		return index.search(query, sellerId);
	}
}

package com.andaru.ecommerce.search.application.port;

import com.andaru.ecommerce.search.domain.IndexedProduct;
import com.andaru.ecommerce.search.domain.SearchPage;

public interface ProductIndex {

	void put(IndexedProduct product);

	SearchPage search(String query, String sellerId);
}

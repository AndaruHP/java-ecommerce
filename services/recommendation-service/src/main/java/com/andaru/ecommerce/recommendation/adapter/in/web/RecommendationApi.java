package com.andaru.ecommerce.recommendation.adapter.in.web;

import com.andaru.ecommerce.recommendation.domain.ScoredSku;
import java.util.List;

record RecommendationResponse(List<Item> items) {

	static RecommendationResponse from(List<ScoredSku> skus) {
		return new RecommendationResponse(skus.stream().map(item -> new Item(item.sku(), item.score())).toList());
	}
}

record Item(String sku, long score) {}

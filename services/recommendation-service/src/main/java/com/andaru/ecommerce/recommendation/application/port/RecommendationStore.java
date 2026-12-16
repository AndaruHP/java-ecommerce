package com.andaru.ecommerce.recommendation.application.port;

import com.andaru.ecommerce.recommendation.domain.ScoredSku;
import java.util.List;

public interface RecommendationStore {

	void incrementTrending(String sku);

	List<ScoredSku> trending(int limit);

	void pair(String left, String right);

	List<ScoredSku> boughtTogether(String sku, int limit);

	void rememberSku(String sku);

	List<String> knownSkus();
}

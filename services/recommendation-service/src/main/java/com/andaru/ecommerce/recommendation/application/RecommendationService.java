package com.andaru.ecommerce.recommendation.application;

import com.andaru.ecommerce.recommendation.application.port.RecommendationStore;
import com.andaru.ecommerce.recommendation.domain.ScoredSku;
import com.andaru.ecommerce.recommendation.domain.SkuFamily;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class RecommendationService {

	static final int LIMIT = 10;

	private final RecommendationStore store;
	private final ConcurrentHashMap<String, String> lastSkuByBuyer = new ConcurrentHashMap<>();

	public RecommendationService(RecommendationStore store) {
		this.store = store;
	}

	public void recordPurchase(String sku, String buyerId) {
		requireSku(sku);
		store.incrementTrending(sku);
		store.rememberSku(sku);
		if (buyerId != null && !buyerId.isBlank()) {
			var previous = lastSkuByBuyer.put(buyerId, sku);
			if (previous != null && !previous.equals(sku)) {
				store.pair(previous, sku);
			}
		}
	}

	public List<ScoredSku> trending() {
		return store.trending(LIMIT);
	}

	public List<ScoredSku> boughtTogether(String sku) {
		requireSku(sku);
		return store.boughtTogether(sku, LIMIT);
	}

	public List<ScoredSku> similar(String sku) {
		requireSku(sku);
		var family = SkuFamily.of(sku);
		return store.knownSkus().stream()
				.filter(candidate -> !candidate.equals(sku) && SkuFamily.of(candidate).equals(family))
				.map(candidate -> new ScoredSku(candidate, 1))
				.limit(LIMIT)
				.toList();
	}

	private static void requireSku(String sku) {
		if (sku == null || sku.isBlank()) {
			throw new IllegalArgumentException("sku must not be blank");
		}
	}
}

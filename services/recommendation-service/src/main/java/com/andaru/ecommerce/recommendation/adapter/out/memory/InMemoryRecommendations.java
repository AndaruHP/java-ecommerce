package com.andaru.ecommerce.recommendation.adapter.out.memory;

import com.andaru.ecommerce.recommendation.application.port.RecommendationStore;
import com.andaru.ecommerce.recommendation.domain.ScoredSku;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "recommendation.store.redis", havingValue = "false")
class InMemoryRecommendations implements RecommendationStore {

	private final ConcurrentHashMap<String, LongAdder> trending = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<String, ConcurrentHashMap<String, LongAdder>> pairs = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<String, Boolean> skus = new ConcurrentHashMap<>();

	@Override
	public void incrementTrending(String sku) {
		trending.computeIfAbsent(sku, key -> new LongAdder()).increment();
	}

	@Override
	public List<ScoredSku> trending(int limit) {
		return trending.entrySet().stream()
				.map(entry -> new ScoredSku(entry.getKey(), entry.getValue().sum()))
				.sorted(Comparator.comparingLong(ScoredSku::score).reversed().thenComparing(ScoredSku::sku))
				.limit(limit)
				.toList();
	}

	@Override
	public void pair(String left, String right) {
		pairs.computeIfAbsent(left, key -> new ConcurrentHashMap<>())
				.computeIfAbsent(right, key -> new LongAdder())
				.increment();
		pairs.computeIfAbsent(right, key -> new ConcurrentHashMap<>())
				.computeIfAbsent(left, key -> new LongAdder())
				.increment();
	}

	@Override
	public List<ScoredSku> boughtTogether(String sku, int limit) {
		var neighbours = pairs.getOrDefault(sku, new ConcurrentHashMap<>());
		return neighbours.entrySet().stream()
				.map(entry -> new ScoredSku(entry.getKey(), entry.getValue().sum()))
				.sorted(Comparator.comparingLong(ScoredSku::score).reversed().thenComparing(ScoredSku::sku))
				.limit(limit)
				.toList();
	}

	@Override
	public void rememberSku(String sku) {
		skus.put(sku, true);
	}

	@Override
	public List<String> knownSkus() {
		return List.copyOf(skus.keySet());
	}
}

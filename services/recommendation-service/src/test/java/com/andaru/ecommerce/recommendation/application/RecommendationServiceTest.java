package com.andaru.ecommerce.recommendation.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.andaru.ecommerce.recommendation.application.port.RecommendationStore;
import com.andaru.ecommerce.recommendation.domain.ScoredSku;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import org.junit.jupiter.api.Test;

class RecommendationServiceTest {

	@Test
	void trendingOrdersByPurchaseCount() {
		var service = new RecommendationService(new MapStore());
		service.recordPurchase("MUG-RED", "buyer-1");
		service.recordPurchase("MUG-RED", "buyer-2");
		service.recordPurchase("TEA-TIN", "buyer-3");
		assertEquals("MUG-RED", service.trending().getFirst().sku());
		assertEquals(2, service.trending().getFirst().score());
	}

	@Test
	void sequentialPurchasesBySameBuyerAreBoughtTogether() {
		var service = new RecommendationService(new MapStore());
		service.recordPurchase("MUG-RED", "buyer-1");
		service.recordPurchase("TEA-TIN", "buyer-1");
		assertEquals("TEA-TIN", service.boughtTogether("MUG-RED").getFirst().sku());
		assertEquals("MUG-RED", service.boughtTogether("TEA-TIN").getFirst().sku());
	}

	@Test
	void similarUsesSkuFamilyPrefix() {
		var service = new RecommendationService(new MapStore());
		service.recordPurchase("MUG-RED", "buyer-1");
		service.recordPurchase("MUG-BLUE", "buyer-2");
		service.recordPurchase("TEA-TIN", "buyer-3");
		var similar = service.similar("MUG-RED");
		assertEquals(1, similar.size());
		assertEquals("MUG-BLUE", similar.getFirst().sku());
	}

	static final class MapStore implements RecommendationStore {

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
					.sorted(Comparator.comparingLong(ScoredSku::score).reversed())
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
			return pairs.getOrDefault(sku, new ConcurrentHashMap<>()).entrySet().stream()
					.map(entry -> new ScoredSku(entry.getKey(), entry.getValue().sum()))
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
}

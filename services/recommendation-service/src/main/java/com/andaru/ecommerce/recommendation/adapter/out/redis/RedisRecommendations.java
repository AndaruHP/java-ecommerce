package com.andaru.ecommerce.recommendation.adapter.out.redis;

import com.andaru.ecommerce.recommendation.application.port.RecommendationStore;
import com.andaru.ecommerce.recommendation.domain.ScoredSku;
import java.util.List;
import java.util.Set;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "recommendation.store.redis", havingValue = "true", matchIfMissing = true)
class RedisRecommendations implements RecommendationStore {

	private static final String TRENDING = "reco:trending";
	private static final String SKUS = "reco:skus";

	private final StringRedisTemplate redis;

	RedisRecommendations(StringRedisTemplate redis) {
		this.redis = redis;
	}

	@Override
	public void incrementTrending(String sku) {
		redis.opsForZSet().incrementScore(TRENDING, sku, 1);
	}

	@Override
	public List<ScoredSku> trending(int limit) {
		var range = redis.opsForZSet().reverseRangeWithScores(TRENDING, 0, limit - 1L);
		if (range == null) {
			return List.of();
		}
		return range.stream()
				.filter(tuple -> tuple.getValue() != null)
				.map(tuple -> new ScoredSku(tuple.getValue(), score(tuple.getScore())))
				.toList();
	}

	@Override
	public void pair(String left, String right) {
		redis.opsForZSet().incrementScore(together(left), right, 1);
		redis.opsForZSet().incrementScore(together(right), left, 1);
	}

	@Override
	public List<ScoredSku> boughtTogether(String sku, int limit) {
		var range = redis.opsForZSet().reverseRangeWithScores(together(sku), 0, limit - 1L);
		if (range == null) {
			return List.of();
		}
		return range.stream()
				.filter(tuple -> tuple.getValue() != null)
				.map(tuple -> new ScoredSku(tuple.getValue(), score(tuple.getScore())))
				.toList();
	}

	@Override
	public void rememberSku(String sku) {
		redis.opsForSet().add(SKUS, sku);
	}

	@Override
	public List<String> knownSkus() {
		Set<String> members = redis.opsForSet().members(SKUS);
		return members == null ? List.of() : List.copyOf(members);
	}

	private static String together(String sku) {
		return "reco:together:" + sku;
	}

	private static long score(Double value) {
		return value == null ? 0 : value.longValue();
	}
}

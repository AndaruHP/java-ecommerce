package com.andaru.ecommerce.catalog.adapter.out.redis;

import com.andaru.ecommerce.catalog.application.port.ProductCache;
import com.andaru.ecommerce.catalog.domain.Money;
import com.andaru.ecommerce.catalog.domain.Product;
import com.andaru.ecommerce.catalog.domain.Sku;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@ConditionalOnProperty(name = "catalog.cache.redis", havingValue = "true", matchIfMissing = true)
class RedisProductCache implements ProductCache {

	private final StringRedisTemplate redis;
	private final JsonMapper json;
	private final Duration ttl;

	RedisProductCache(
			StringRedisTemplate redis, JsonMapper json, @Value("${catalog.cache.ttl}") Duration ttl) {
		this.redis = redis;
		this.json = json;
		this.ttl = ttl;
	}

	@Override
	public Optional<Product> findById(UUID id) {
		return read(idKey(id));
	}

	@Override
	public Optional<Product> findBySku(String sku) {
		return read(skuKey(sku));
	}

	@Override
	public void put(Product product) {
		var body = json.writeValueAsString(CachedProduct.from(product));
		redis.opsForValue().set(idKey(product.id()), body, ttl);
		for (var sku : product.skus()) {
			redis.opsForValue().set(skuKey(sku.code()), body, ttl);
		}
	}

	@Override
	public void evict(Product product) {
		redis.delete(idKey(product.id()));
		for (var sku : product.skus()) {
			redis.delete(skuKey(sku.code()));
		}
	}

	private Optional<Product> read(String key) {
		var body = redis.opsForValue().get(key);
		if (body == null || body.isBlank()) {
			return Optional.empty();
		}
		return Optional.of(json.readValue(body, CachedProduct.class).toDomain());
	}

	private static String idKey(UUID id) {
		return "catalog:product:" + id;
	}

	private static String skuKey(String sku) {
		return "catalog:sku:" + sku;
	}

	record CachedProduct(UUID id, String name, String sellerId, boolean hidden, List<CachedSku> skus) {

		static CachedProduct from(Product product) {
			return new CachedProduct(
					product.id(),
					product.name(),
					product.sellerId(),
					product.hidden(),
					product.skus().stream().map(CachedSku::from).toList());
		}

		Product toDomain() {
			return new Product(id, name, skus.stream().map(CachedSku::toDomain).toList(), sellerId, hidden);
		}
	}

	record CachedSku(String code, String amount, String currency) {

		static CachedSku from(Sku sku) {
			return new CachedSku(
					sku.code(), sku.price().amount().toPlainString(), sku.price().currency().getCurrencyCode());
		}

		Sku toDomain() {
			return new Sku(code, Money.of(amount, currency));
		}
	}
}

package com.andaru.ecommerce.cart.adapter.out.redis;

import com.andaru.ecommerce.cart.adapter.out.persistence.JpaCartStore;
import com.andaru.ecommerce.cart.application.port.CartRepository;
import com.andaru.ecommerce.cart.domain.Cart;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
class DurableCartRepository implements CartRepository {

	private final RedisCart redis;
	private final JpaCartStore table;

	DurableCartRepository(
			StringRedisTemplate redis, @Value("${cart.ttl}") Duration ttl, JpaCartStore table) {
		this.redis = new RedisCart(redis, ttl);
		this.table = table;
	}

	@Override
	public Cart find(String ownerId) {
		if (redis.contains(ownerId)) {
			return redis.find(ownerId);
		}
		var stored = table.find(ownerId);
		if (!stored.items().isEmpty()) {
			redis.save(stored);
		}
		return stored;
	}

	@Override
	public void save(Cart cart) {
		table.save(cart);
		redis.save(cart);
	}

	@Override
	public void delete(String ownerId) {
		table.delete(ownerId);
		redis.delete(ownerId);
	}
}

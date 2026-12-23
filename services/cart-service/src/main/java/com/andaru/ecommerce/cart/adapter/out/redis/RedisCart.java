package com.andaru.ecommerce.cart.adapter.out.redis;

import com.andaru.ecommerce.cart.application.port.CartRepository;
import com.andaru.ecommerce.cart.domain.Cart;
import com.andaru.ecommerce.cart.domain.CartItem;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
class RedisCart implements CartRepository {

	private static final String SELLER = "_seller";
	private static final String SKU_PREFIX = "sku:";

	private final StringRedisTemplate redis;
	private final Duration ttl;

	RedisCart(StringRedisTemplate redis, @Value("${cart.ttl}") Duration ttl) {
		this.redis = redis;
		this.ttl = ttl;
	}

	@Override
	public Cart find(String ownerId) {
		var entries = redis.opsForHash().entries(key(ownerId));
		if (entries.isEmpty()) {
			return Cart.empty(ownerId);
		}
		var sellerId = string(entries.get(SELLER));
		var items = new ArrayList<CartItem>();
		for (var entry : entries.entrySet()) {
			var field = string(entry.getKey());
			if (field.startsWith(SKU_PREFIX)) {
				items.add(readItem(field.substring(SKU_PREFIX.length()), string(entry.getValue())));
			}
		}
		return new Cart(ownerId, sellerId, items);
	}

	@Override
	public void save(Cart cart) {
		var key = key(cart.ownerId());
		redis.delete(key);
		if (cart.items().isEmpty()) {
			return;
		}
		var hash = new HashMap<String, String>();
		hash.put(SELLER, cart.sellerId());
		for (var item : cart.items()) {
			hash.put(
					SKU_PREFIX + item.sku(),
					item.quantity() + "|" + item.unitAmount() + "|" + item.currency());
		}
		// ponytail: GET+SET is not atomic under concurrent add; upgrade to WATCH/MULTI or a Lua script
		redis.opsForHash().putAll(key, hash);
		redis.expire(key, ttl);
	}

	@Override
	public void delete(String ownerId) {
		redis.delete(key(ownerId));
	}

	private static CartItem readItem(String sku, String raw) {
		var parts = raw.split("\\|", 3);
		if (parts.length == 3) {
			return new CartItem(sku, Integer.parseInt(parts[0]), parts[1], parts[2]);
		}
		return new CartItem(sku, Integer.parseInt(raw));
	}

	private static String key(String ownerId) {
		return "cart:" + ownerId;
	}

	private static String string(Object value) {
		return value == null ? "" : value.toString();
	}
}

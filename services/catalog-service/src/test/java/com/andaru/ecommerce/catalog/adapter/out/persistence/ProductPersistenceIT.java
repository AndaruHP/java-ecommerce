package com.andaru.ecommerce.catalog.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.andaru.ecommerce.catalog.application.ProductNotFoundException;
import com.andaru.ecommerce.catalog.application.ProductService;
import com.andaru.ecommerce.catalog.domain.Money;
import com.andaru.ecommerce.catalog.domain.Product;
import com.andaru.ecommerce.catalog.domain.Sku;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mongodb.MongoDBContainer;

@SpringBootTest(
		properties = {
			"catalog.cache.redis=false",
			"catalog.events.kafka=false",
			"spring.autoconfigure.exclude="
					+ "org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration,"
					+ "org.springframework.boot.data.redis.autoconfigure.DataRedisReactiveAutoConfiguration,"
					+ "org.springframework.boot.data.redis.autoconfigure.DataRedisRepositoriesAutoConfiguration,"
					+ "org.springframework.boot.data.redis.autoconfigure.health.DataRedisHealthContributorAutoConfiguration,"
					+ "org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration"
		})
@Testcontainers
class ProductPersistenceIT {

	@Container
	@ServiceConnection
	static MongoDBContainer mongo = new MongoDBContainer("mongo:8");

	@Autowired
	ProductService products;

	@Test
	void createThenGetRoundTripsMoney() {
		Product created = products.create(
				"Ceramic mug", List.of(new Sku("MUG-RED", Money.of("25000.00", "IDR"))), "sub-bob");
		Product found = products.get(created.id());
		assertEquals(created.id(), found.id());
		assertEquals("Ceramic mug", found.name());
		assertEquals("sub-bob", found.sellerId());
		assertEquals(Money.of("25000.00", "IDR"), found.skus().getFirst().price());
	}

	@Test
	void getBySkuFindsTheProduct() {
		products.create("Ceramic mug", List.of(new Sku("MUG-RED", Money.of("25000.00", "IDR"))), "sub-bob");
		assertEquals("Ceramic mug", products.getBySku("MUG-RED").name());
	}

	@Test
	void missingProductThrows() {
		assertThrows(
				ProductNotFoundException.class,
				() -> products.get(UUID.fromString("00000000-0000-0000-0000-000000000000")));
	}

	@Test
	void hideRemovesFromPublicGetAndList() {
		Product created = products.create(
				"Hidden teapot", List.of(new Sku("TEA-HIDE", Money.of("10000.00", "IDR"))), "sub-bob");
		products.hide(created.id());
		assertThrows(ProductNotFoundException.class, () -> products.get(created.id()));
		var page = products.list(0, 50);
		assertEquals(true, page.items().stream().noneMatch(product -> product.id().equals(created.id())));
	}

	@Test
	void listPagesByName() {
		var sku = List.of(new Sku("MUG", Money.of("10000.00", "IDR")));
		products.create("Beta mug", sku, "sub-bob");
		products.create("Alpha mug", sku, "sub-bob");
		var page = products.list(0, 1);
		assertEquals(1, page.items().size());
		assertEquals(2, page.totalElements());
		assertEquals("Alpha mug", page.items().getFirst().name());
	}
}

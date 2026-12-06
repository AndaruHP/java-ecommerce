package com.andaru.ecommerce.inventory.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.andaru.ecommerce.inventory.application.StockService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.OptimisticLockingFailureException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(properties = "spring.kafka.listener.auto-startup=false")
@Testcontainers
class StockOptimisticLockIT {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

	@Autowired
	StockService stock;

	@Autowired
	SpringDataStockItemRepository rows;

	@Test
	void staleRowCannotOverwriteNewerStock() {
		stock.upsert("MUG-RED", 10);
		var stale = rows.findById("MUG-RED").orElseThrow();

		stock.reserve("MUG-RED", 1);
		assertEquals(9, stock.get("MUG-RED").available());

		stale.replaceAvailable(0);
		assertThrows(OptimisticLockingFailureException.class, () -> rows.saveAndFlush(stale));
		assertEquals(9, stock.get("MUG-RED").available());
	}
}

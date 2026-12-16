package com.andaru.ecommerce.inventory;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ThreadAndPoolTuningTest {

	@Test
	void virtualThreadsAndHikariArePinned() throws Exception {
		var yml = Files.readString(Path.of("src/main/resources/application.yml"));
		assertTrue(yml.contains("virtual:"));
		assertTrue(yml.contains("enabled: true"));
		assertTrue(yml.contains("maximum-pool-size: 10"));
		assertTrue(yml.contains("minimum-idle: 10"));
		assertTrue(yml.contains("pool-name: inventory"));
	}
}

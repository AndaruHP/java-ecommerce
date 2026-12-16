package com.andaru.ecommerce.inventory.adapter.in.kafka;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class SchemaRegistryConfig {

	@Bean
	SchemaRegistry schemaRegistry(@Value("${schema.registry.url}") String url) {
		if ("memory".equals(url)) {
			return new MemorySchemaRegistry();
		}
		return new HttpSchemaRegistry(url);
	}

	@Bean
	OrderPlacedAvro orderPlacedAvro(SchemaRegistry registry) {
		return new OrderPlacedAvro(registry);
	}
}

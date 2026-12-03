package com.andaru.ecommerce.catalog.adapter.out.persistence;

import com.andaru.ecommerce.catalog.application.port.ProductRepository;
import com.andaru.ecommerce.catalog.domain.Product;
import java.util.Optional;
import java.util.UUID;
import org.bson.UuidRepresentation;
import org.springframework.boot.mongodb.autoconfigure.MongoClientSettingsBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

@Repository
class MongoProductRepository implements ProductRepository {

	private final MongoTemplate mongo;

	MongoProductRepository(MongoTemplate mongo) {
		this.mongo = mongo;
	}

	@Override
	public Product save(Product product) {
		mongo.save(ProductDocument.from(product));
		return product;
	}

	@Override
	public Optional<Product> findById(UUID id) {
		return Optional.ofNullable(mongo.findById(id, ProductDocument.class)).map(ProductDocument::toDomain);
	}
}

@Configuration
class MongoAdapterConfig {

	@Bean
	MongoClientSettingsBuilderCustomizer standardUuid() {
		return builder -> builder.uuidRepresentation(UuidRepresentation.STANDARD);
	}
}

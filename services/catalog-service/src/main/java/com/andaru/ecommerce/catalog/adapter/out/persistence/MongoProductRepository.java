package com.andaru.ecommerce.catalog.adapter.out.persistence;

import com.andaru.ecommerce.catalog.application.PagedProducts;
import com.andaru.ecommerce.catalog.application.port.ProductRepository;
import com.andaru.ecommerce.catalog.domain.Product;
import java.util.Optional;
import java.util.UUID;
import org.bson.UuidRepresentation;
import org.springframework.boot.mongodb.autoconfigure.MongoClientSettingsBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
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

	@Override
	public Optional<Product> findBySku(String sku) {
		var query = Query.query(Criteria.where("skus.code").is(sku));
		return Optional.ofNullable(mongo.findOne(query, ProductDocument.class)).map(ProductDocument::toDomain);
	}

	@Override
	public PagedProducts findPage(int page, int size) {
		var visible = Criteria.where("hidden").ne(true);
		var pageable = PageRequest.of(page, size, Sort.by("name").ascending());
		var items = mongo.find(Query.query(visible).with(pageable), ProductDocument.class).stream()
				.map(ProductDocument::toDomain)
				.toList();
		long total = mongo.count(Query.query(visible), ProductDocument.class);
		return new PagedProducts(items, page, size, total);
	}
}

@Configuration
class MongoAdapterConfig {

	@Bean
	MongoClientSettingsBuilderCustomizer standardUuid() {
		return builder -> builder.uuidRepresentation(UuidRepresentation.STANDARD);
	}
}

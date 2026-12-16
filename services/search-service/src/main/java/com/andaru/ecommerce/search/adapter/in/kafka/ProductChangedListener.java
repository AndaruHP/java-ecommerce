package com.andaru.ecommerce.search.adapter.in.kafka;

import com.andaru.ecommerce.search.application.SearchService;
import java.util.List;
import java.util.UUID;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
class ProductChangedListener {

	static final String TOPIC = "catalog.catalog.product.changed.v1";

	private final SearchService search;
	private final JsonMapper json;

	ProductChangedListener(SearchService search, JsonMapper json) {
		this.search = search;
		this.json = json;
	}

	@KafkaListener(topics = TOPIC)
	void onMessage(byte[] value) {
		var message = json.readValue(value, Changed.class);
		var skus = message.skus() == null ? List.<SkuView>of() : message.skus();
		search.accept(
				message.id(),
				message.name(),
				message.sellerId(),
				skus.stream().map(SkuView::code).toList(),
				message.hidden());
	}

	record Changed(UUID id, String name, String sellerId, boolean hidden, List<SkuView> skus) {}

	record SkuView(String code, String amount, String currency) {}
}

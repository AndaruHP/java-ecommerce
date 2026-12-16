package com.andaru.ecommerce.catalog.adapter.out.kafka;

import com.andaru.ecommerce.catalog.application.port.ProductEvents;
import com.andaru.ecommerce.catalog.domain.Product;
import com.andaru.ecommerce.catalog.domain.Sku;
import java.util.List;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@ConditionalOnProperty(name = "catalog.events.kafka", havingValue = "true")
class KafkaProductEvents implements ProductEvents {

	static final String TOPIC = "catalog.catalog.product.changed.v1";

	private final KafkaTemplate<String, byte[]> kafka;
	private final JsonMapper json;

	KafkaProductEvents(KafkaTemplate<String, byte[]> kafka, JsonMapper json) {
		this.kafka = kafka;
		this.json = json;
	}

	@Override
	public void changed(Product product) {
		kafka.send(TOPIC, product.id().toString(), json.writeValueAsBytes(ProductChangedMessage.from(product)));
	}

	record ProductChangedMessage(UUID id, String name, String sellerId, boolean hidden, List<SkuView> skus) {

		static ProductChangedMessage from(Product product) {
			return new ProductChangedMessage(
					product.id(),
					product.name(),
					product.sellerId(),
					product.hidden(),
					product.skus().stream().map(SkuView::from).toList());
		}
	}

	record SkuView(String code, String amount, String currency) {

		static SkuView from(Sku sku) {
			return new SkuView(
					sku.code(), sku.price().amount().toPlainString(), sku.price().currency().getCurrencyCode());
		}
	}
}

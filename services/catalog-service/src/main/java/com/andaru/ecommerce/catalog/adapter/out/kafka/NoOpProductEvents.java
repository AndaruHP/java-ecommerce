package com.andaru.ecommerce.catalog.adapter.out.kafka;

import com.andaru.ecommerce.catalog.application.port.ProductEvents;
import com.andaru.ecommerce.catalog.domain.Product;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "catalog.events.kafka", havingValue = "false", matchIfMissing = true)
class NoOpProductEvents implements ProductEvents {

	@Override
	public void changed(Product product) {
		// tests and local runs without a broker
	}
}

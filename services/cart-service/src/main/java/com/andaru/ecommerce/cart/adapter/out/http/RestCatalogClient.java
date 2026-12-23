package com.andaru.ecommerce.cart.adapter.out.http;

import com.andaru.ecommerce.cart.application.SkuNotFoundException;
import com.andaru.ecommerce.cart.application.port.CatalogClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class RestCatalogClient implements CatalogClient {

	private final RestClient http;

	RestCatalogClient(RestClient.Builder builder, @Value("${catalog.base-url}") String baseUrl) {
		this.http = builder.baseUrl(baseUrl).build();
	}

	@Override
	public Product findBySku(String sku) {
		var body = http.get()
				.uri("/api/1.0/products/sku/{sku}", sku)
				.retrieve()
				.onStatus(status -> status.value() == HttpStatus.NOT_FOUND.value(), (request, response) -> {
					throw new SkuNotFoundException(sku);
				})
				.onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
					throw new SkuNotFoundException(sku);
				})
				.body(CatalogProduct.class);
		if (body == null || body.sellerId() == null || body.sellerId().isBlank() || body.skus() == null) {
			throw new SkuNotFoundException(sku);
		}
		var match = body.skus().stream()
				.filter(item -> sku.equals(item.code()))
				.findFirst()
				.orElseThrow(() -> new SkuNotFoundException(sku));
		if (match.price() == null || match.price().amount() == null || match.price().currency() == null) {
			throw new SkuNotFoundException(sku);
		}
		return new Product(body.sellerId(), match.price().amount(), match.price().currency());
	}

	private record CatalogProduct(String sellerId, java.util.List<CatalogSku> skus) {}

	private record CatalogSku(String code, CatalogPrice price) {}

	private record CatalogPrice(String amount, String currency) {}
}

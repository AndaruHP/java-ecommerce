package com.andaru.ecommerce.admin.adapter.out.http;

import com.andaru.ecommerce.admin.application.port.CatalogModeration;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class RestCatalogModeration implements CatalogModeration {

	private final RestClient http;

	RestCatalogModeration(RestClient.Builder builder, @Value("${catalog.base-url}") String baseUrl) {
		this.http = builder.clone().baseUrl(baseUrl).build();
	}

	@Override
	public void hide(UUID productId, String accessToken) {
		http.post()
				.uri("/api/1.0/products/{id}/hide", productId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.retrieve()
				.toBodilessEntity();
	}

	@Override
	public void unhide(UUID productId, String accessToken) {
		http.post()
				.uri("/api/1.0/products/{id}/unhide", productId)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.retrieve()
				.toBodilessEntity();
	}
}

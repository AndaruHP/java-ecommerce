package com.andaru.ecommerce.order.adapter.out.http;

import com.andaru.ecommerce.order.application.InventoryRejectedException;
import com.andaru.ecommerce.order.application.port.InventoryClient;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class RestInventoryClient implements InventoryClient {

	private final RestClient restClient;

	RestInventoryClient(RestClient.Builder builder, @Value("${inventory.base-url}") String baseUrl) {
		this.restClient = builder.baseUrl(baseUrl).build();
	}

	@Override
	@Retry(name = "inventory")
	@CircuitBreaker(name = "inventory")
	public void reserve(String sku, int quantity) {
		restClient
				.post()
				.uri("/api/1.0/stock/{sku}/reserve", sku)
				.contentType(MediaType.APPLICATION_JSON)
				.body(new ReserveBody(quantity))
				.retrieve()
				.onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
					throw new InventoryRejectedException(sku, response.getStatusCode().value());
				})
				.toBodilessEntity();
	}

	@Override
	@Retry(name = "inventory")
	@CircuitBreaker(name = "inventory")
	public void release(String sku, int quantity) {
		restClient
				.post()
				.uri("/api/1.0/stock/{sku}/release", sku)
				.contentType(MediaType.APPLICATION_JSON)
				.body(new ReserveBody(quantity))
				.retrieve()
				.toBodilessEntity();
	}

	private record ReserveBody(int quantity) {}
}

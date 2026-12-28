package com.andaru.ecommerce.order.adapter.out.http;

import com.andaru.ecommerce.order.application.port.CartClient;
import io.micrometer.observation.ObservationRegistry;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class RestCartClient implements CartClient {

	private final RestClient http;

	RestCartClient(ObservationRegistry observations, @Value("${cart.base-url}") String baseUrl) {
		// Own builder: the auto RestClient.Builder carries the inventory client-credentials interceptor,
		// which would replace the buyer's JWT. The registry is still required so GET and DELETE are
		// client spans and cart-service continues the same trace.
		this.http = RestClient.builder().baseUrl(baseUrl).observationRegistry(observations).build();
	}

	@Override
	public Snapshot get() {
		var body = http.get()
				.uri("/api/1.0/cart")
				.header(HttpHeaders.AUTHORIZATION, bearer())
				.retrieve()
				.body(CartBody.class);
		if (body == null || body.items() == null) {
			return new Snapshot(List.of());
		}
		return new Snapshot(
				body.items().stream()
						.map(item -> new Snapshot.Item(item.sku(), item.quantity(), item.unitAmount(), item.currency()))
						.toList(),
				body.sellerId());
	}

	@Override
	public void clear() {
		http.delete()
				.uri("/api/1.0/cart")
				.header(HttpHeaders.AUTHORIZATION, bearer())
				.retrieve()
				.toBodilessEntity();
	}

	private static String bearer() {
		var authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
			return "Bearer " + jwt.getTokenValue();
		}
		throw new IllegalStateException("checkout requires a JWT");
	}

	private record CartBody(String sellerId, List<CartItemBody> items) {}

	private record CartItemBody(String sku, int quantity, String unitAmount, String currency) {}
}

package com.andaru.ecommerce.admin.adapter.out.http;

import com.andaru.ecommerce.admin.application.port.IdentityAdmin;
import com.andaru.ecommerce.admin.domain.SellerApplication;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class RestIdentityAdmin implements IdentityAdmin {

	private final RestClient http;

	RestIdentityAdmin(RestClient.Builder builder, @Value("${identity.base-url}") String baseUrl) {
		this.http = builder.clone().baseUrl(baseUrl).build();
	}

	@Override
	public List<SellerApplication> pending(String accessToken) {
		var body = http.get()
				.uri("/api/1.0/seller-applications")
				.header(HttpHeaders.AUTHORIZATION, bearer(accessToken))
				.retrieve()
				.body(ProfileView[].class);
		if (body == null) {
			return List.of();
		}
		return Arrays.stream(body).map(ProfileView::toDomain).toList();
	}

	@Override
	public SellerApplication approve(UUID id, String accessToken) {
		return post(id, "approve", accessToken);
	}

	@Override
	public SellerApplication reject(UUID id, String accessToken) {
		return post(id, "reject", accessToken);
	}

	private SellerApplication post(UUID id, String action, String accessToken) {
		var body = http.post()
				.uri("/api/1.0/seller-applications/{id}/{action}", id, action)
				.header(HttpHeaders.AUTHORIZATION, bearer(accessToken))
				.retrieve()
				.body(ProfileView.class);
		if (body == null) {
			throw new IllegalStateException("identity returned empty " + action);
		}
		return body.toDomain();
	}

	private static String bearer(String accessToken) {
		return "Bearer " + accessToken;
	}

	record ProfileView(UUID id, String displayName, UUID sellerApplicationId, String sellerStatus) {

		SellerApplication toDomain() {
			return new SellerApplication(id, displayName, sellerApplicationId, sellerStatus);
		}
	}
}

package com.andaru.ecommerce.identity.adapter.out.keycloak;

import com.andaru.ecommerce.identity.application.port.SellerRoleGranter;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

@Component
class KeycloakSellerRoleGranter implements SellerRoleGranter {

	private final RestClient http;
	private final String realm;
	private final String username;
	private final String password;

	KeycloakSellerRoleGranter(
			@Value("${keycloak.admin-url}") String adminUrl,
			@Value("${keycloak.realm}") String realm,
			@Value("${keycloak.admin-username}") String username,
			@Value("${keycloak.admin-password}") String password) {
		this.http = RestClient.builder().baseUrl(adminUrl).build();
		this.realm = realm;
		this.username = username;
		this.password = password;
	}

	@Override
	public void grantSeller(String keycloakSubject) {
		var token = adminToken();
		var role = http.get()
				.uri("/admin/realms/{realm}/roles/seller", realm)
				.header("Authorization", "Bearer " + token)
				.retrieve()
				.body(RoleView.class);
		if (role == null || role.id() == null) {
			throw new IllegalStateException("Keycloak seller role was not found");
		}
		http.post()
				.uri("/admin/realms/{realm}/users/{id}/role-mappings/realm", realm, keycloakSubject)
				.header("Authorization", "Bearer " + token)
				.contentType(MediaType.APPLICATION_JSON)
				.body(List.of(Map.of("id", role.id(), "name", role.name())))
				.retrieve()
				.toBodilessEntity();
	}

	private String adminToken() {
		var form = new LinkedMultiValueMap<String, String>();
		form.add("grant_type", "password");
		form.add("client_id", "admin-cli");
		form.add("username", username);
		form.add("password", password);
		var body = http.post()
				.uri("/realms/master/protocol/openid-connect/token")
				.contentType(MediaType.APPLICATION_FORM_URLENCODED)
				.body(form)
				.retrieve()
				.body(TokenView.class);
		if (body == null || body.access_token() == null) {
			throw new IllegalStateException("Keycloak admin token was empty");
		}
		return body.access_token();
	}

	private record TokenView(String access_token) {}

	private record RoleView(String id, String name) {}
}

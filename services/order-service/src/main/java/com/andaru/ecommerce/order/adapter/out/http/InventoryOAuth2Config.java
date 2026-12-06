package com.andaru.ecommerce.order.adapter.out.http;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.client.OAuth2ClientHttpRequestInterceptor;

@Configuration
@ConditionalOnProperty(name = "inventory.oauth2", havingValue = "true")
class InventoryOAuth2Config {

	@Bean
	OAuth2AuthorizedClientManager inventoryClientManager(
			ClientRegistrationRepository registrations, OAuth2AuthorizedClientService clients) {
		var manager = new AuthorizedClientServiceOAuth2AuthorizedClientManager(registrations, clients);
		manager.setAuthorizedClientProvider(
				OAuth2AuthorizedClientProviderBuilder.builder().clientCredentials().build());
		return manager;
	}

	@Bean
	RestClientCustomizer inventoryBearer(OAuth2AuthorizedClientManager manager) {
		return builder -> {
			var interceptor = new OAuth2ClientHttpRequestInterceptor(manager);
			interceptor.setClientRegistrationIdResolver(request -> "inventory");
			builder.requestInterceptor(interceptor);
		};
	}
}

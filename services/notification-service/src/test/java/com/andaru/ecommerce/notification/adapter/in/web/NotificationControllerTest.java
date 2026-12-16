package com.andaru.ecommerce.notification.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.notification.application.DeliveryNotFoundException;
import com.andaru.ecommerce.notification.application.NotificationService;
import com.andaru.ecommerce.notification.domain.Delivery;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = NotificationController.class)
@Import({SecurityConfig.class, NotificationExceptionHandler.class})
class NotificationControllerTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private NotificationService notifications;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void serviceRoleReadsDelivery() throws Exception {
		var orderId = UUID.fromString("00000000-0000-4000-8000-000000000001");
		when(notifications.get(orderId))
				.thenReturn(new Delivery(orderId, "buyer@marketplace.local", "MUG-RED", 2, Instant.parse("2026-01-01T00:00:00Z")));
		mvc.perform(get("/api/1.0/notifications/deliveries/" + orderId)
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_service"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sku").value("MUG-RED"))
				.andExpect(jsonPath("$.to").value("buyer@marketplace.local"));
	}

	@Test
	void missingDeliveryIs404() throws Exception {
		var orderId = UUID.randomUUID();
		when(notifications.get(orderId)).thenThrow(new DeliveryNotFoundException(orderId));
		mvc.perform(get("/api/1.0/notifications/deliveries/" + orderId)
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_service"))))
				.andExpect(status().isNotFound());
	}

	@Test
	void buyerCannotRead() throws Exception {
		mvc.perform(get("/api/1.0/notifications/deliveries/" + UUID.randomUUID())
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_buyer"))))
				.andExpect(status().isForbidden());
	}
}

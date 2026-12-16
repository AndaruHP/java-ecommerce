package com.andaru.ecommerce.order.adapter.in.web;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.order.application.OrderService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = PaymentWebhookController.class)
@Import({SecurityConfig.class, OrderExceptionHandler.class})
@TestPropertySource(properties = "payment.webhook-secret=local-payment-secret")
class PaymentWebhookControllerTest {

	private static final String WEBHOOK = "/api/1.0/orders/payments/webhook";
	private static final UUID ORDER_ID = UUID.fromString("00000000-0000-4000-8000-000000000001");

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private OrderService orders;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void validSecretAppliesPayment() throws Exception {
		mvc.perform(post(WEBHOOK)
						.header("X-Webhook-Secret", "local-payment-secret")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"paymentId":"00000000-0000-4000-8000-000000000002","orderId":"%s","status":"SUCCEEDED"}
								""".formatted(ORDER_ID)))
				.andExpect(status().isNoContent());
		verify(orders).applyPayment(ORDER_ID, "SUCCEEDED");
	}

	@Test
	void wrongSecretIsUnauthorized() throws Exception {
		mvc.perform(post(WEBHOOK)
						.header("X-Webhook-Secret", "nope")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"paymentId":"00000000-0000-4000-8000-000000000002","orderId":"%s","status":"SUCCEEDED"}
								""".formatted(ORDER_ID)))
				.andExpect(status().isUnauthorized());
		verify(orders, never()).applyPayment(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
	}
}

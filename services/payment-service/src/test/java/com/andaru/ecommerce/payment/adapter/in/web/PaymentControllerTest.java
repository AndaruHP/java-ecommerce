package com.andaru.ecommerce.payment.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.payment.application.PaymentService;
import com.andaru.ecommerce.payment.domain.Money;
import com.andaru.ecommerce.payment.domain.Payment;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = PaymentController.class)
@Import({SecurityConfig.class, PaymentExceptionHandler.class})
class PaymentControllerTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private PaymentService payments;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void chargeAsServiceReturnsCreated() throws Exception {
		var orderId = UUID.fromString("00000000-0000-4000-8000-000000000001");
		var paymentId = UUID.fromString("00000000-0000-4000-8000-000000000002");
		when(payments.charge(orderId, Payment.Outcome.SUCCESS, Money.of("100000.00", "IDR")))
				.thenReturn(new Payment(paymentId, orderId, Payment.Outcome.SUCCESS, Payment.Status.SUCCEEDED));
		mvc.perform(post("/api/1.0/payments")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_service")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"orderId":"%s","outcome":"SUCCESS","amount":"100000.00","currency":"IDR"}
								""".formatted(orderId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(paymentId.toString()))
				.andExpect(jsonPath("$.status").value("SUCCEEDED"));
	}

	@Test
	void chargeReturnsLedgerWhenPresent() throws Exception {
		var orderId = UUID.fromString("00000000-0000-4000-8000-000000000001");
		var paymentId = UUID.fromString("00000000-0000-4000-8000-000000000002");
		var gross = com.andaru.ecommerce.payment.domain.Money.of("100000.00", "IDR");
		var commission = gross.percent(10);
		when(payments.charge(orderId, Payment.Outcome.SUCCESS, Money.of("100000.00", "IDR")))
				.thenReturn(new Payment(
						paymentId,
						orderId,
						Payment.Outcome.SUCCESS,
						Payment.Status.SUCCEEDED,
						gross,
						commission,
						gross.minus(commission)));
		mvc.perform(post("/api/1.0/payments")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_service")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"orderId":"%s","outcome":"SUCCESS","amount":"100000.00","currency":"IDR"}
								""".formatted(orderId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.commission.amount").value("10000.00"))
				.andExpect(jsonPath("$.payout.amount").value("90000.00"));
	}

	@Test
	void adminListsSucceeded() throws Exception {
		when(payments.succeeded()).thenReturn(List.of());
		mvc.perform(get("/api/1.0/payments").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_admin"))))
				.andExpect(status().isOk());
	}

	@Test
	void chargeAsCustomerIsForbidden() throws Exception {
		mvc.perform(post("/api/1.0/payments")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"orderId":"00000000-0000-4000-8000-000000000001","outcome":"SUCCESS","amount":"100000.00","currency":"IDR"}
								"""))
				.andExpect(status().isForbidden());
	}
}

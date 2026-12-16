package com.andaru.ecommerce.promotion.adapter.in.web;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.promotion.application.PromotionService;
import com.andaru.ecommerce.promotion.application.VoucherRejectedException;
import com.andaru.ecommerce.promotion.domain.Reservation;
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

@WebMvcTest(controllers = PromotionController.class)
@Import({SecurityConfig.class, PromotionExceptionHandler.class})
class PromotionControllerTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private PromotionService promotions;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void serviceRoleReservesSave10() throws Exception {
		var orderId = UUID.randomUUID();
		when(promotions.reserve(orderId, "SAVE10")).thenReturn(new Reservation(orderId, "SAVE10", 10));
		mvc.perform(post("/api/1.0/promotions/reservations")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_service")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"orderId\":\"" + orderId + "\",\"code\":\"SAVE10\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.percentOff").value(10));
	}

	@Test
	void unknownVoucherIs409() throws Exception {
		var orderId = UUID.randomUUID();
		when(promotions.reserve(orderId, "NOPE")).thenThrow(new VoucherRejectedException("unknown voucher: NOPE"));
		mvc.perform(post("/api/1.0/promotions/reservations")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_service")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"orderId\":\"" + orderId + "\",\"code\":\"NOPE\"}"))
				.andExpect(status().isConflict());
	}

	@Test
	void buyerCannotReserve() throws Exception {
		mvc.perform(post("/api/1.0/promotions/reservations")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_buyer")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"orderId\":\"" + UUID.randomUUID() + "\",\"code\":\"SAVE10\"}"))
				.andExpect(status().isForbidden());
	}

	@Test
	void releaseIs204() throws Exception {
		var orderId = UUID.randomUUID();
		doNothing().when(promotions).release(orderId);
		mvc.perform(post("/api/1.0/promotions/reservations/" + orderId + "/release")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_service"))))
				.andExpect(status().isNoContent());
	}
}

package com.andaru.ecommerce.shipping.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.shipping.application.ShippingService;
import com.andaru.ecommerce.shipping.domain.Rate;
import com.andaru.ecommerce.shipping.domain.Shipment;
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

@WebMvcTest(controllers = ShippingController.class)
@Import({SecurityConfig.class, ShippingExceptionHandler.class})
class ShippingControllerTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private ShippingService shipping;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void ratesAsService() throws Exception {
		when(shipping.rates(2)).thenReturn(List.of(new Rate("JNE", "REG", 30_000, "IDR", 3)));
		mvc.perform(get("/api/1.0/shipping/rates").param("quantity", "2")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_service"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].courier").value("JNE"))
				.andExpect(jsonPath("$[0].amount").value(30000));
	}

	@Test
	void createAsServiceReturnsCreated() throws Exception {
		var orderId = UUID.fromString("00000000-0000-4000-8000-000000000001");
		var shipmentId = UUID.fromString("00000000-0000-4000-8000-000000000002");
		when(shipping.create(orderId, "MUG-RED", 2, "JNE", Shipment.Outcome.SUCCESS))
				.thenReturn(new Shipment(shipmentId, orderId, "MUG-RED", 2, "JNE", 30_000, "IDR", Shipment.Status.CREATED));
		mvc.perform(post("/api/1.0/shipping/shipments")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_service")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"orderId":"%s","sku":"MUG-RED","quantity":2,"courier":"JNE","outcome":"SUCCESS"}
								""".formatted(orderId)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value(shipmentId.toString()))
				.andExpect(jsonPath("$.status").value("CREATED"));
	}

	@Test
	void createAsCustomerIsForbidden() throws Exception {
		mvc.perform(post("/api/1.0/shipping/shipments")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"orderId":"00000000-0000-4000-8000-000000000001","sku":"MUG-RED","quantity":1,"courier":"JNE","outcome":"SUCCESS"}
								"""))
				.andExpect(status().isForbidden());
	}
}

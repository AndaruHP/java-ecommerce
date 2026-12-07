package com.andaru.ecommerce.cart.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.cart.application.CartService;
import com.andaru.ecommerce.cart.domain.Cart;
import com.andaru.ecommerce.cart.domain.MixedSellerException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = CartController.class)
@Import({SecurityConfig.class, CartExceptionHandler.class})
class CartControllerTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private CartService carts;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void getRequiresToken() throws Exception {
		mvc.perform(get("/api/1.0/cart")).andExpect(status().isUnauthorized());
	}

	@Test
	void addReturnsCart() throws Exception {
		when(carts.add("sub-alice", "MUG-RED", 2))
				.thenReturn(Cart.empty("sub-alice").add("MUG-RED", 2, "sub-bob"));
		mvc.perform(post("/api/1.0/cart/items")
						.with(jwt().jwt(token -> token.subject("sub-alice"))
								.authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"sku":"MUG-RED","quantity":2}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sellerId").value("sub-bob"))
				.andExpect(jsonPath("$.items[0].quantity").value(2));
	}

	@Test
	void addMixedSellerReturnsConflict() throws Exception {
		when(carts.add("sub-alice", "TEA-GREEN", 1))
				.thenThrow(new MixedSellerException("sub-bob", "sub-carol"));
		mvc.perform(post("/api/1.0/cart/items")
						.with(jwt().jwt(token -> token.subject("sub-alice"))
								.authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"sku":"TEA-GREEN","quantity":1}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.title").value("Single Seller Cart"));
	}
}

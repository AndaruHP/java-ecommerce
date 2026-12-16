package com.andaru.ecommerce.inventory.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.inventory.application.StockNotFoundException;
import com.andaru.ecommerce.inventory.application.StockService;
import com.andaru.ecommerce.inventory.domain.InsufficientStockException;
import com.andaru.ecommerce.inventory.domain.StockItem;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = StockController.class)
@Import(SecurityConfig.class)
class StockControllerTest {

	private static final MediaType PROBLEM_JSON = MediaType.parseMediaType("application/problem+json");
	private static final String STOCK = "/api/1.0/stock";

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private StockService stock;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void upsertRejectsNegativeAvailable() throws Exception {
		mvc.perform(put(STOCK + "/MUG-RED")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_seller")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"available":-1}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.title").value("Bad Request"))
				.andExpect(jsonPath("$.errors[0].field").value("available"));
	}

	@Test
	void getMissingSkuReturnsProblemDetail() throws Exception {
		when(stock.get("NOPE")).thenThrow(new StockNotFoundException("NOPE"));
		mvc.perform(get(STOCK + "/NOPE"))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.title").value("Stock Not Found"));
	}

	@Test
	void getWithoutTokenIsAllowed() throws Exception {
		when(stock.get("MUG-RED")).thenReturn(new StockItem("MUG-RED", 5));
		mvc.perform(get(STOCK + "/MUG-RED"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sku").value("MUG-RED"))
				.andExpect(jsonPath("$.available").value(5));
	}

	@Test
	void reserveReturnsRemaining() throws Exception {
		when(stock.reserve("MUG-RED", 2)).thenReturn(new StockItem("MUG-RED", 8));
		mvc.perform(post(STOCK + "/MUG-RED/reserve")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_service")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"quantity":2}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sku").value("MUG-RED"))
				.andExpect(jsonPath("$.available").value(8));
	}

	@Test
	void reserveWithoutTokenIsUnauthorized() throws Exception {
		mvc.perform(post(STOCK + "/MUG-RED/reserve")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"quantity":2}
								"""))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void releaseReturnsRemaining() throws Exception {
		when(stock.release("MUG-RED", 2)).thenReturn(new StockItem("MUG-RED", 10));
		mvc.perform(post(STOCK + "/MUG-RED/release")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_service")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"quantity":2}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sku").value("MUG-RED"))
				.andExpect(jsonPath("$.available").value(10));
	}

	@Test
	void releaseAsCustomerIsForbidden() throws Exception {
		mvc.perform(post(STOCK + "/MUG-RED/release")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"quantity":2}
								"""))
				.andExpect(status().isForbidden());
	}

	@Test
	void reserveAsCustomerIsForbidden() throws Exception {
		mvc.perform(post(STOCK + "/MUG-RED/reserve")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"quantity":2}
								"""))
				.andExpect(status().isForbidden());
	}

	@Test
	void reserveInsufficientReturnsConflict() throws Exception {
		when(stock.reserve("MUG-RED", 5)).thenThrow(new InsufficientStockException("MUG-RED", 5, 2));
		mvc.perform(post(STOCK + "/MUG-RED/reserve")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_service")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"quantity":5}
								"""))
				.andExpect(status().isConflict())
				.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.title").value("Insufficient Stock"));
	}

	@Test
	void reserveStaleVersionReturnsConflict() throws Exception {
		when(stock.reserve("MUG-RED", 1)).thenThrow(new OptimisticLockingFailureException("stale"));
		mvc.perform(post(STOCK + "/MUG-RED/reserve")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_service")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"quantity":1}
								"""))
				.andExpect(status().isConflict())
				.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.title").value("Concurrent Update"));
	}
}

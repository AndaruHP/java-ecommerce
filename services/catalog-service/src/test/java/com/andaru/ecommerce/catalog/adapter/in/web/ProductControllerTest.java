package com.andaru.ecommerce.catalog.adapter.in.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.catalog.application.PagedProducts;
import com.andaru.ecommerce.catalog.application.ProductNotFoundException;
import com.andaru.ecommerce.catalog.application.ProductService;
import com.andaru.ecommerce.catalog.domain.Money;
import com.andaru.ecommerce.catalog.domain.Product;
import com.andaru.ecommerce.catalog.domain.Sku;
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

@WebMvcTest(controllers = ProductController.class)
@Import(SecurityConfig.class)
class ProductControllerTest {

	private static final MediaType PROBLEM_JSON = MediaType.parseMediaType("application/problem+json");
	private static final String PRODUCTS = "/api/1.0/products";

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private ProductService products;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void createRejectsBlankNameWithProblemDetail() throws Exception {
		mvc.perform(post(PRODUCTS)
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_seller")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"","skus":[{"code":"MUG-RED","price":{"amount":"25000.00","currency":"IDR"}}]}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.title").value("Bad Request"))
				.andExpect(jsonPath("$.errors[0].field").value("name"));
	}

	@Test
	void createWithoutTokenIsUnauthorized() throws Exception {
		mvc.perform(post(PRODUCTS)
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Mug","skus":[{"code":"MUG-RED","price":{"amount":"25000.00","currency":"IDR"}}]}
								"""))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void createStampsJwtSubjectAsSellerId() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		when(products.create(eq("Mug"), any(), eq("sub-bob")))
				.thenReturn(new Product(id, "Mug", List.of(new Sku("MUG-RED", Money.of("25000.00", "IDR"))), "sub-bob"));
		mvc.perform(post(PRODUCTS)
						.with(jwt().jwt(token -> token.subject("sub-bob"))
								.authorities(new SimpleGrantedAuthority("ROLE_seller")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Mug","skus":[{"code":"MUG-RED","price":{"amount":"25000.00","currency":"IDR"}}]}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.sellerId").value("sub-bob"));
	}

	@Test
	void createAsCustomerIsForbidden() throws Exception {
		mvc.perform(post(PRODUCTS)
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"Mug","skus":[{"code":"MUG-RED","price":{"amount":"25000.00","currency":"IDR"}}]}
								"""))
				.andExpect(status().isForbidden());
	}

	@Test
	void getBySkuReturnsProduct() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		when(products.getBySku("MUG-RED"))
				.thenReturn(new Product(id, "Mug", List.of(new Sku("MUG-RED", Money.of("25000.00", "IDR"))), "sub-bob"));
		mvc.perform(get(PRODUCTS + "/sku/{code}", "MUG-RED"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sellerId").value("sub-bob"));
	}

	@Test
	void getMissingProductReturnsProblemDetail() throws Exception {
		var id = UUID.fromString("00000000-0000-0000-0000-000000000000");
		when(products.get(id)).thenThrow(new ProductNotFoundException(id));
		mvc.perform(get(PRODUCTS + "/{id}", id))
				.andExpect(status().isNotFound())
				.andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.title").value("Product Not Found"));
	}

	@Test
	void listReturnsPage() throws Exception {
		when(products.list(0, 20)).thenReturn(new PagedProducts(List.of(), 0, 20, 0));
		mvc.perform(get(PRODUCTS))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items").isArray())
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(20))
				.andExpect(jsonPath("$.totalElements").value(0));
	}

	@Test
	void adminHidesProduct() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		when(products.hide(id))
				.thenReturn(new Product(id, "Mug", List.of(new Sku("MUG-RED", Money.of("25000.00", "IDR"))), "sub-bob", true));
		mvc.perform(post(PRODUCTS + "/{id}/hide", id)
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_admin"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.hidden").value(true));
	}

	@Test
	void sellerCannotHide() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		mvc.perform(post(PRODUCTS + "/{id}/hide", id)
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_seller"))))
				.andExpect(status().isForbidden());
	}

	@Test
	void sellerRenamesOwnProduct() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		when(products.rename(id, "Big mug", "sub-bob", false))
				.thenReturn(new Product(id, "Big mug", List.of(new Sku("MUG-RED", Money.of("25000.00", "IDR"))), "sub-bob"));
		mvc.perform(put(PRODUCTS + "/{id}", id)
						.with(jwt().jwt(token -> token.subject("sub-bob"))
								.authorities(new SimpleGrantedAuthority("ROLE_seller")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Big mug\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Big mug"));
	}
}

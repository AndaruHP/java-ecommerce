package com.andaru.ecommerce.catalog.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.catalog.application.PagedProducts;
import com.andaru.ecommerce.catalog.application.ProductNotFoundException;
import com.andaru.ecommerce.catalog.application.ProductService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = ProductController.class)
class ProductControllerTest {

	private static final MediaType PROBLEM_JSON = MediaType.parseMediaType("application/problem+json");
	private static final String PRODUCTS = "/api/1.0/products";

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private ProductService products;

	@Test
	void createRejectsBlankNameWithProblemDetail() throws Exception {
		mvc.perform(post(PRODUCTS)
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
}

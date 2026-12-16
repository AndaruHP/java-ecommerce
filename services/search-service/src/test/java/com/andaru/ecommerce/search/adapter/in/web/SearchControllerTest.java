package com.andaru.ecommerce.search.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.search.application.SearchService;
import com.andaru.ecommerce.search.domain.IndexedProduct;
import com.andaru.ecommerce.search.domain.SearchPage;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = SearchController.class)
@Import(SecurityConfig.class)
class SearchControllerTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private SearchService search;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void publicSearchReturnsHitsAndFacets() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		when(search.search("mug", null))
				.thenReturn(new SearchPage(
						List.of(new IndexedProduct(id, "Ceramic mug", "sub-bob", List.of("MUG-RED"))),
						List.of(new SearchPage.Facet("sub-bob", 1))));
		mvc.perform(get("/api/1.0/search").param("q", "mug"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items[0].name").value("Ceramic mug"))
				.andExpect(jsonPath("$.sellers[0].value").value("sub-bob"))
				.andExpect(jsonPath("$.sellers[0].count").value(1));
	}
}

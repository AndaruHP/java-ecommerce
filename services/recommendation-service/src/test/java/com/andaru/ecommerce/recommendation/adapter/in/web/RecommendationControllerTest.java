package com.andaru.ecommerce.recommendation.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.recommendation.application.RecommendationService;
import com.andaru.ecommerce.recommendation.domain.ScoredSku;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = RecommendationController.class)
@Import(SecurityConfig.class)
class RecommendationControllerTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private RecommendationService recommendations;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void trendingIsPublic() throws Exception {
		when(recommendations.trending()).thenReturn(List.of(new ScoredSku("MUG-RED", 3)));
		mvc.perform(get("/api/1.0/recommendations/trending"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items[0].sku").value("MUG-RED"))
				.andExpect(jsonPath("$.items[0].score").value(3));
	}

	@Test
	void similarRequiresSku() throws Exception {
		when(recommendations.similar("MUG-RED")).thenReturn(List.of(new ScoredSku("MUG-BLUE", 1)));
		mvc.perform(get("/api/1.0/recommendations/similar").param("sku", "MUG-RED"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.items[0].sku").value("MUG-BLUE"));
	}
}

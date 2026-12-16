package com.andaru.ecommerce.review.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.review.application.ReviewNotAllowedException;
import com.andaru.ecommerce.review.application.ReviewService;
import com.andaru.ecommerce.review.domain.Review;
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

@WebMvcTest(controllers = ReviewController.class)
@Import({SecurityConfig.class, ReviewExceptionHandler.class})
class ReviewControllerTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private ReviewService reviews;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void customerCreatesReview() throws Exception {
		var orderId = UUID.fromString("00000000-0000-4000-8000-000000000001");
		var reviewId = UUID.fromString("00000000-0000-4000-8000-000000000002");
		when(reviews.create(orderId, "user", 5, "nice"))
				.thenReturn(new Review(reviewId, orderId, "MUG-RED", "user", 5, "nice"));
		mvc.perform(post("/api/1.0/reviews")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"orderId\":\"" + orderId + "\",\"rating\":5,\"comment\":\"nice\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.sku").value("MUG-RED"));
	}

	@Test
	void notAllowedIs409() throws Exception {
		var orderId = UUID.randomUUID();
		when(reviews.create(orderId, "user", 5, "nice"))
				.thenThrow(new ReviewNotAllowedException("order is not a completed purchase"));
		mvc.perform(post("/api/1.0/reviews")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"orderId\":\"" + orderId + "\",\"rating\":5,\"comment\":\"nice\"}"))
				.andExpect(status().isConflict());
	}

	@Test
	void listBySkuIsPublic() throws Exception {
		when(reviews.listBySku("MUG-RED")).thenReturn(List.of());
		mvc.perform(get("/api/1.0/reviews").param("sku", "MUG-RED")).andExpect(status().isOk());
	}
}

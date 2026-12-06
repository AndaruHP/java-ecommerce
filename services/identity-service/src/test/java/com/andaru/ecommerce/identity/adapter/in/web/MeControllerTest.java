package com.andaru.ecommerce.identity.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.identity.application.IdentityService;
import com.andaru.ecommerce.identity.domain.Profile;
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

@WebMvcTest(controllers = MeController.class)
@Import({SecurityConfig.class, IdentityExceptionHandler.class})
class MeControllerTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private IdentityService identities;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void meRequiresToken() throws Exception {
		mvc.perform(get("/api/1.0/me")).andExpect(status().isUnauthorized());
	}

	@Test
	void meReturnsProfile() throws Exception {
		var profile = new Profile(
				UUID.fromString("00000000-0000-4000-8000-000000000001"),
				"sub-alice",
				"Alice",
				java.util.List.of(),
				null);
		when(identities.me("sub-alice", "alice")).thenReturn(profile);
		mvc.perform(get("/api/1.0/me")
						.with(jwt().jwt(token -> token.subject("sub-alice").claim("preferred_username", "alice"))
								.authorities(new SimpleGrantedAuthority("ROLE_customer"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.displayName").value("Alice"));
	}

	@Test
	void applyAsSeller() throws Exception {
		var profile = Profile.open("sub-alice", "Alice");
		profile.applyAsSeller();
		when(identities.applyAsSeller("sub-alice")).thenReturn(profile);
		mvc.perform(post("/api/1.0/me/seller-application")
						.with(jwt().jwt(token -> token.subject("sub-alice"))
								.authorities(new SimpleGrantedAuthority("ROLE_customer"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sellerStatus").value("PENDING"));
	}

	@Test
	void addAddressRejectsBlankCity() throws Exception {
		mvc.perform(post("/api/1.0/me/addresses")
						.with(jwt().jwt(token -> token.subject("sub-alice"))
								.authorities(new SimpleGrantedAuthority("ROLE_customer")))
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"line1":"Jl. Sudirman","city":"","postalCode":"12190"}
								"""))
				.andExpect(status().isBadRequest());
	}
}

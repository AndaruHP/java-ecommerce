package com.andaru.ecommerce.identity.adapter.in.web;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.identity.application.IdentityService;
import com.andaru.ecommerce.identity.domain.Profile;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = SellerApplicationAdminController.class)
@Import(SecurityConfig.class)
class SellerApplicationAdminControllerTest {

	private static final UUID APP = UUID.fromString("00000000-0000-4000-8000-000000000009");

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private IdentityService identities;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void pendingForbiddenForCustomer() throws Exception {
		mvc.perform(get("/api/1.0/seller-applications")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer"))))
				.andExpect(status().isForbidden());
	}

	@Test
	void approveAsAdmin() throws Exception {
		var profile = Profile.open("sub-alice", "Alice");
		profile.applyAsSeller();
		profile.approveSeller();
		when(identities.approve(APP)).thenReturn(profile);
		mvc.perform(post("/api/1.0/seller-applications/" + APP + "/approve")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_admin"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sellerStatus").value("APPROVED"));
	}

	@Test
	void pendingListAsAdmin() throws Exception {
		when(identities.pendingSellers()).thenReturn(List.of());
		mvc.perform(get("/api/1.0/seller-applications")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_admin"))))
				.andExpect(status().isOk());
	}
}

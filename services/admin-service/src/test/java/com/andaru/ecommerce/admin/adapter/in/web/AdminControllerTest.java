package com.andaru.ecommerce.admin.adapter.in.web;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.andaru.ecommerce.admin.application.AdminService;
import com.andaru.ecommerce.admin.domain.PayoutReport;
import com.andaru.ecommerce.admin.domain.SellerApplication;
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

@WebMvcTest(controllers = AdminController.class)
@Import(SecurityConfig.class)
class AdminControllerTest {

	@Autowired
	private MockMvc mvc;

	@MockitoBean
	private AdminService admin;

	@MockitoBean
	private JwtDecoder jwtDecoder;

	@Test
	void customerCannotListSellers() throws Exception {
		mvc.perform(get("/api/1.0/admin/seller-applications")
						.with(jwt().authorities(new SimpleGrantedAuthority("ROLE_customer"))))
				.andExpect(status().isForbidden());
	}

	@Test
	void adminListsPayouts() throws Exception {
		when(admin.payouts("token-value"))
				.thenReturn(new PayoutReport(List.of(), "0.00", "0.00", "0.00", "IDR"));
		mvc.perform(get("/api/1.0/admin/payouts")
						.with(jwt().jwt(jwt -> jwt.tokenValue("token-value"))
								.authorities(new SimpleGrantedAuthority("ROLE_admin"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalPayout").value("0.00"));
	}

	@Test
	void adminHidesProduct() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		mvc.perform(post("/api/1.0/admin/products/{id}/hide", id)
						.with(jwt().jwt(jwt -> jwt.tokenValue("tok"))
								.authorities(new SimpleGrantedAuthority("ROLE_admin"))))
				.andExpect(status().isNoContent());
		verify(admin).hideProduct(id, "tok");
	}

	@Test
	void adminApprovesSeller() throws Exception {
		var id = UUID.fromString("00000000-0000-4000-8000-000000000009");
		when(admin.approveSeller(id, "tok"))
				.thenReturn(new SellerApplication(id, "Alice", id, "APPROVED"));
		mvc.perform(post("/api/1.0/admin/seller-applications/{id}/approve", id)
						.with(jwt().jwt(jwt -> jwt.tokenValue("tok"))
								.authorities(new SimpleGrantedAuthority("ROLE_admin"))))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sellerStatus").value("APPROVED"));
	}
}

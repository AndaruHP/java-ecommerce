package com.andaru.ecommerce.identity.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.andaru.ecommerce.identity.application.IdentityService;
import com.andaru.ecommerce.identity.application.port.SellerRoleGranter;
import com.andaru.ecommerce.identity.domain.SellerStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers
class ProfilePersistenceIT {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

	@MockitoBean
	JwtDecoder jwtDecoder;

	@MockitoBean
	SellerRoleGranter roles;

	@Autowired
	IdentityService identities;

	@Test
	void meApplyApproveRoundTrip() {
		var created = identities.me("sub-alice", "Alice");
		assertEquals("Alice", created.displayName());
		identities.addAddress("sub-alice", "Jl. Sudirman 1", "Jakarta", "12190");
		var applied = identities.applyAsSeller("sub-alice");
		assertEquals(SellerStatus.PENDING, applied.sellerApplication().status());
		var approved = identities.approve(applied.sellerApplication().id());
		assertEquals(SellerStatus.APPROVED, approved.sellerApplication().status());
		assertEquals(1, identities.me("sub-alice", "Alice").addresses().size());
	}
}

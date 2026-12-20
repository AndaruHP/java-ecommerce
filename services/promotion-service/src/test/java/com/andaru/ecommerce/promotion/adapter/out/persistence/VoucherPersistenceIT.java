package com.andaru.ecommerce.promotion.adapter.out.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.andaru.ecommerce.promotion.application.PromotionService;
import com.andaru.ecommerce.promotion.application.port.VoucherRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@Testcontainers
class VoucherPersistenceIT {

	@Container
	@ServiceConnection
	static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

	@MockitoBean
	JwtDecoder jwtDecoder;

	@Autowired
	PromotionService promotions;

	@Autowired
	VoucherRepository vouchers;

	@Test
	@Transactional
	void reserveThenReleaseRestoresTheSeededQuota() {
		var orderId = UUID.randomUUID();
		assertEquals(100, vouchers.findByCode("SAVE10").orElseThrow().remaining());
		promotions.reserve(orderId, "SAVE10");
		assertEquals(99, vouchers.findByCode("SAVE10").orElseThrow().remaining());
		promotions.release(orderId);
		assertEquals(100, vouchers.findByCode("SAVE10").orElseThrow().remaining());
	}
}

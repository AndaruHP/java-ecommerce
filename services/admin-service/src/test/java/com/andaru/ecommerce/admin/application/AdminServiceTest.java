package com.andaru.ecommerce.admin.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.andaru.ecommerce.admin.application.port.CatalogModeration;
import com.andaru.ecommerce.admin.application.port.IdentityAdmin;
import com.andaru.ecommerce.admin.application.port.PaymentLedger;
import com.andaru.ecommerce.admin.domain.PayoutLine;
import com.andaru.ecommerce.admin.domain.SellerApplication;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AdminServiceTest {

	@Test
	void payoutsSumSucceededLines() {
		var payments = new FakePayments();
		payments.lines.add(new PayoutLine(
				UUID.randomUUID(), UUID.randomUUID(), "100000.00", "10000.00", "90000.00", "IDR"));
		payments.lines.add(new PayoutLine(
				UUID.randomUUID(), UUID.randomUUID(), "100000.00", "10000.00", "90000.00", "IDR"));
		var report = new AdminService(new FakeIdentity(), new FakeCatalog(), payments).payouts("token");
		assertEquals("200000.00", report.totalGross());
		assertEquals("20000.00", report.totalCommission());
		assertEquals("180000.00", report.totalPayout());
		assertEquals(2, report.payments().size());
	}

	@Test
	void hideForwardsToCatalog() {
		var catalog = new FakeCatalog();
		var id = UUID.fromString("00000000-0000-4000-8000-000000000001");
		new AdminService(new FakeIdentity(), catalog, new FakePayments()).hideProduct(id, "tok");
		assertEquals(id, catalog.hidden);
		assertEquals("tok", catalog.token);
	}

	static final class FakeIdentity implements IdentityAdmin {
		@Override
		public List<SellerApplication> pending(String accessToken) {
			return List.of();
		}

		@Override
		public SellerApplication approve(UUID id, String accessToken) {
			return new SellerApplication(id, "Alice", id, "APPROVED");
		}

		@Override
		public SellerApplication reject(UUID id, String accessToken) {
			return new SellerApplication(id, "Alice", id, "REJECTED");
		}
	}

	static final class FakeCatalog implements CatalogModeration {
		UUID hidden;
		String token;

		@Override
		public void hide(UUID productId, String accessToken) {
			this.hidden = productId;
			this.token = accessToken;
		}

		@Override
		public void unhide(UUID productId, String accessToken) {
			this.hidden = null;
			this.token = accessToken;
		}
	}

	static final class FakePayments implements PaymentLedger {
		final List<PayoutLine> lines = new ArrayList<>();

		@Override
		public List<PayoutLine> succeeded(String accessToken) {
			return List.copyOf(lines);
		}
	}
}

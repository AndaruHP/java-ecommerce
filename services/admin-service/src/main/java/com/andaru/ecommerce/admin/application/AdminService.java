package com.andaru.ecommerce.admin.application;

import com.andaru.ecommerce.admin.application.port.CatalogModeration;
import com.andaru.ecommerce.admin.application.port.IdentityAdmin;
import com.andaru.ecommerce.admin.application.port.PaymentLedger;
import com.andaru.ecommerce.admin.domain.PayoutLine;
import com.andaru.ecommerce.admin.domain.PayoutReport;
import com.andaru.ecommerce.admin.domain.SellerApplication;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

	private final IdentityAdmin identities;
	private final CatalogModeration catalog;
	private final PaymentLedger payments;

	public AdminService(IdentityAdmin identities, CatalogModeration catalog, PaymentLedger payments) {
		this.identities = identities;
		this.catalog = catalog;
		this.payments = payments;
	}

	public List<SellerApplication> pendingSellers(String accessToken) {
		return identities.pending(accessToken);
	}

	public SellerApplication approveSeller(UUID id, String accessToken) {
		return identities.approve(id, accessToken);
	}

	public SellerApplication rejectSeller(UUID id, String accessToken) {
		return identities.reject(id, accessToken);
	}

	public void hideProduct(UUID productId, String accessToken) {
		catalog.hide(productId, accessToken);
	}

	public void unhideProduct(UUID productId, String accessToken) {
		catalog.unhide(productId, accessToken);
	}

	public PayoutReport payouts(String accessToken) {
		var lines = payments.succeeded(accessToken);
		var currency = lines.stream().map(PayoutLine::currency).filter(value -> value != null).findFirst().orElse("IDR");
		return new PayoutReport(
				lines,
				sum(lines, PayoutLine::gross),
				sum(lines, PayoutLine::commission),
				sum(lines, PayoutLine::payout),
				currency);
	}

	private static String sum(List<PayoutLine> lines, java.util.function.Function<PayoutLine, String> amount) {
		var total = BigDecimal.ZERO;
		for (var line : lines) {
			var value = amount.apply(line);
			if (value != null && !value.isBlank()) {
				total = total.add(new BigDecimal(value));
			}
		}
		return total.setScale(2, java.math.RoundingMode.HALF_EVEN).toPlainString();
	}
}

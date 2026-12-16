package com.andaru.ecommerce.admin.adapter.out.http;

import com.andaru.ecommerce.admin.application.port.PaymentLedger;
import com.andaru.ecommerce.admin.domain.PayoutLine;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class RestPaymentLedger implements PaymentLedger {

	private final RestClient http;

	RestPaymentLedger(RestClient.Builder builder, @Value("${payment.base-url}") String baseUrl) {
		this.http = builder.clone().baseUrl(baseUrl).build();
	}

	@Override
	public List<PayoutLine> succeeded(String accessToken) {
		var body = http.get()
				.uri("/api/1.0/payments")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
				.retrieve()
				.body(PaymentView[].class);
		if (body == null) {
			return List.of();
		}
		return Arrays.stream(body).map(PaymentView::toDomain).toList();
	}

	record MoneyView(String amount, String currency) {}

	record PaymentView(UUID id, UUID orderId, MoneyView gross, MoneyView commission, MoneyView payout) {

		PayoutLine toDomain() {
			var currency = payout != null ? payout.currency() : gross != null ? gross.currency() : "IDR";
			return new PayoutLine(
					id,
					orderId,
					gross == null ? null : gross.amount(),
					commission == null ? null : commission.amount(),
					payout == null ? null : payout.amount(),
					currency);
		}
	}
}

package com.andaru.ecommerce.admin.adapter.in.web;

import com.andaru.ecommerce.admin.domain.PayoutLine;
import com.andaru.ecommerce.admin.domain.PayoutReport;
import com.andaru.ecommerce.admin.domain.SellerApplication;
import java.util.List;
import java.util.UUID;

record SellerApplicationResponse(UUID id, String displayName, UUID sellerApplicationId, String sellerStatus) {

	static SellerApplicationResponse from(SellerApplication application) {
		return new SellerApplicationResponse(
				application.id(),
				application.displayName(),
				application.sellerApplicationId(),
				application.sellerStatus());
	}
}

record PayoutReportResponse(
		List<PayoutLineResponse> payments,
		String totalGross,
		String totalCommission,
		String totalPayout,
		String currency) {

	static PayoutReportResponse from(PayoutReport report) {
		return new PayoutReportResponse(
				report.payments().stream().map(PayoutLineResponse::from).toList(),
				report.totalGross(),
				report.totalCommission(),
				report.totalPayout(),
				report.currency());
	}
}

record PayoutLineResponse(
		UUID paymentId, UUID orderId, String gross, String commission, String payout, String currency) {

	static PayoutLineResponse from(PayoutLine line) {
		return new PayoutLineResponse(
				line.paymentId(), line.orderId(), line.gross(), line.commission(), line.payout(), line.currency());
	}
}

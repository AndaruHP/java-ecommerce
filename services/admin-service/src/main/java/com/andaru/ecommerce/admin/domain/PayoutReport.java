package com.andaru.ecommerce.admin.domain;

import java.util.List;

public record PayoutReport(
		List<PayoutLine> payments, String totalGross, String totalCommission, String totalPayout, String currency) {}

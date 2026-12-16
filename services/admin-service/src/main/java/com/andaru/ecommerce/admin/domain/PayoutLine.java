package com.andaru.ecommerce.admin.domain;

import java.util.UUID;

public record PayoutLine(
		UUID paymentId, UUID orderId, String gross, String commission, String payout, String currency) {}

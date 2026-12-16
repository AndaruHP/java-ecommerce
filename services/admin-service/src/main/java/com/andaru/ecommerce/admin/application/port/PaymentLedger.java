package com.andaru.ecommerce.admin.application.port;

import com.andaru.ecommerce.admin.domain.PayoutLine;
import java.util.List;

public interface PaymentLedger {

	List<PayoutLine> succeeded(String accessToken);
}

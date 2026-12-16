package com.andaru.ecommerce.payment.application.port;

public interface Later {

	void afterDelay(Runnable task);
}

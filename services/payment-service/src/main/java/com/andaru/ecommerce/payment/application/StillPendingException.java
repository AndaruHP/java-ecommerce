package com.andaru.ecommerce.payment.application;

import java.util.UUID;

public class StillPendingException extends RuntimeException {

	public StillPendingException(UUID id) {
		super("payment still pending: " + id);
	}
}

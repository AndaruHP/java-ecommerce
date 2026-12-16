package com.andaru.ecommerce.order.application;

public class VoucherRejectedException extends RuntimeException {

	public VoucherRejectedException(String code) {
		super("voucher rejected: " + code);
	}
}

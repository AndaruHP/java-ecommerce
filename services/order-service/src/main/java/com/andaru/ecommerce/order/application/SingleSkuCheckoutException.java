package com.andaru.ecommerce.order.application;

public class SingleSkuCheckoutException extends RuntimeException {

	public SingleSkuCheckoutException(int distinctSkus) {
		super("checkout still accepts one SKU; cart has " + distinctSkus
				+ " (multi-SKU reserve needs the saga)");
	}
}

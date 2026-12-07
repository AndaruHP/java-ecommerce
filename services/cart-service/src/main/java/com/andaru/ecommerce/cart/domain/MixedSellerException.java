package com.andaru.ecommerce.cart.domain;

public class MixedSellerException extends RuntimeException {

	public MixedSellerException(String existingSellerId, String otherSellerId) {
		super("cart already holds seller " + existingSellerId + "; cannot add seller " + otherSellerId);
	}
}

package com.andaru.ecommerce.recommendation.domain;

public final class SkuFamily {

	private SkuFamily() {}

	public static String of(String sku) {
		if (sku == null || sku.isBlank()) {
			throw new IllegalArgumentException("sku must not be blank");
		}
		var trimmed = sku.trim();
		int dash = trimmed.lastIndexOf('-');
		return dash > 0 ? trimmed.substring(0, dash) : trimmed;
	}
}

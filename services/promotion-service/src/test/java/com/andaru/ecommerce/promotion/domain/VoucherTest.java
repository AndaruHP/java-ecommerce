package com.andaru.ecommerce.promotion.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class VoucherTest {

	@Test
	void reserveDecrementsRemaining() {
		var voucher = new Voucher("save10", 10, 2);
		assertThat(voucher.reserve().remaining()).isEqualTo(1);
	}

	@Test
	void reserveThrowsWhenExhausted() {
		var voucher = new Voucher("SAVE10", 10, 0);
		assertThatThrownBy(voucher::reserve).isInstanceOf(IllegalStateException.class);
	}

	@Test
	void releaseIncrementsRemaining() {
		assertThat(new Voucher("SAVE10", 10, 1).release().remaining()).isEqualTo(2);
	}
}

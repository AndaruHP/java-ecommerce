package com.andaru.ecommerce.promotion.adapter.out.persistence;

import com.andaru.ecommerce.promotion.domain.Voucher;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "vouchers")
class VoucherEntity {

	@Id
	@Column(length = 32)
	private String code;

	@Column(name = "percent_off", nullable = false)
	private int percentOff;

	@Column(nullable = false)
	private int remaining;

	protected VoucherEntity() {}

	static VoucherEntity from(Voucher voucher) {
		var entity = new VoucherEntity();
		entity.code = voucher.code();
		entity.replace(voucher);
		return entity;
	}

	void replace(Voucher voucher) {
		this.percentOff = voucher.percentOff();
		this.remaining = voucher.remaining();
	}

	Voucher toDomain() {
		return new Voucher(code, percentOff, remaining);
	}
}

package com.andaru.ecommerce.promotion.application;

import com.andaru.ecommerce.promotion.application.port.VoucherRepository;
import com.andaru.ecommerce.promotion.domain.Reservation;
import com.andaru.ecommerce.promotion.domain.Voucher;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PromotionService {

	private final VoucherRepository vouchers;

	public PromotionService(VoucherRepository vouchers) {
		this.vouchers = vouchers;
	}

	@Transactional
	public Reservation reserve(UUID orderId, String code) {
		var existing = vouchers.findReservation(orderId);
		if (existing.isPresent()) {
			return existing.get();
		}
		var voucher = vouchers
				.findByCode(normalize(code))
				.orElseThrow(() -> new VoucherRejectedException("unknown voucher: " + code));
		try {
			var reserved = voucher.reserve();
			vouchers.save(reserved);
			var reservation = new Reservation(orderId, reserved.code(), reserved.percentOff());
			vouchers.saveReservation(reservation);
			return reservation;
		} catch (IllegalStateException exception) {
			throw new VoucherRejectedException(exception.getMessage());
		}
	}

	@Transactional
	public void release(UUID orderId) {
		var reservation = vouchers.findReservation(orderId);
		if (reservation.isEmpty()) {
			return;
		}
		vouchers.findByCode(reservation.get().code()).ifPresent(voucher -> vouchers.save(voucher.release()));
		vouchers.deleteReservation(orderId);
	}

	private static String normalize(String code) {
		return code == null ? "" : code.trim().toUpperCase();
	}
}

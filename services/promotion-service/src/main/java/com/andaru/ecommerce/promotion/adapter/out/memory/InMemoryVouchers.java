package com.andaru.ecommerce.promotion.adapter.out.memory;

import com.andaru.ecommerce.promotion.application.port.VoucherRepository;
import com.andaru.ecommerce.promotion.domain.Reservation;
import com.andaru.ecommerce.promotion.domain.Voucher;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
class InMemoryVouchers implements VoucherRepository {

	private final ConcurrentHashMap<String, Voucher> byCode = new ConcurrentHashMap<>();
	private final ConcurrentHashMap<UUID, Reservation> byOrder = new ConcurrentHashMap<>();

	InMemoryVouchers() {
		byCode.put("SAVE10", new Voucher("SAVE10", 10, 100));
	}

	@Override
	public Optional<Voucher> findByCode(String code) {
		return Optional.ofNullable(byCode.get(code));
	}

	@Override
	public Voucher save(Voucher voucher) {
		byCode.put(voucher.code(), voucher);
		return voucher;
	}

	@Override
	public Optional<Reservation> findReservation(UUID orderId) {
		return Optional.ofNullable(byOrder.get(orderId));
	}

	@Override
	public void saveReservation(Reservation reservation) {
		byOrder.put(reservation.orderId(), reservation);
	}

	@Override
	public void deleteReservation(UUID orderId) {
		byOrder.remove(orderId);
	}
}

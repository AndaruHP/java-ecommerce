package com.andaru.ecommerce.promotion.adapter.out.persistence;

import com.andaru.ecommerce.promotion.application.port.VoucherRepository;
import com.andaru.ecommerce.promotion.domain.Reservation;
import com.andaru.ecommerce.promotion.domain.Voucher;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaVoucherRepository implements VoucherRepository {

	private final SpringDataVoucherRepository vouchers;
	private final SpringDataReservationRepository reservations;

	JpaVoucherRepository(SpringDataVoucherRepository vouchers, SpringDataReservationRepository reservations) {
		this.vouchers = vouchers;
		this.reservations = reservations;
	}

	@Override
	public Optional<Voucher> findByCode(String code) {
		return vouchers.findLocked(code).map(VoucherEntity::toDomain);
	}

	@Override
	public Voucher save(Voucher voucher) {
		var entity = vouchers.findById(voucher.code()).orElseGet(() -> VoucherEntity.from(voucher));
		entity.replace(voucher);
		return vouchers.save(entity).toDomain();
	}

	@Override
	public Optional<Reservation> findReservation(UUID orderId) {
		return reservations.findById(orderId).map(ReservationEntity::toDomain);
	}

	@Override
	public void saveReservation(Reservation reservation) {
		reservations.save(ReservationEntity.from(reservation));
	}

	@Override
	public void deleteReservation(UUID orderId) {
		reservations.deleteById(orderId);
	}
}

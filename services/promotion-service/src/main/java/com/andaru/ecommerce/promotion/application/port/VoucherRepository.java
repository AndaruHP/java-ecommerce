package com.andaru.ecommerce.promotion.application.port;

import com.andaru.ecommerce.promotion.domain.Reservation;
import com.andaru.ecommerce.promotion.domain.Voucher;
import java.util.Optional;
import java.util.UUID;

public interface VoucherRepository {

	Optional<Voucher> findByCode(String code);

	Voucher save(Voucher voucher);

	Optional<Reservation> findReservation(UUID orderId);

	void saveReservation(Reservation reservation);

	void deleteReservation(UUID orderId);
}

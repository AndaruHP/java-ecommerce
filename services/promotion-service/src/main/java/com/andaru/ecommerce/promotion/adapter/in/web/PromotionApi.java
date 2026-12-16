package com.andaru.ecommerce.promotion.adapter.in.web;

import com.andaru.ecommerce.promotion.domain.Reservation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

record ReserveRequest(@NotNull UUID orderId, @NotBlank String code) {}

record ReservationResponse(UUID orderId, String code, int percentOff) {

	static ReservationResponse from(Reservation reservation) {
		return new ReservationResponse(reservation.orderId(), reservation.code(), reservation.percentOff());
	}
}

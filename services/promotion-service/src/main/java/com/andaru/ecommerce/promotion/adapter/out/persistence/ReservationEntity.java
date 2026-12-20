package com.andaru.ecommerce.promotion.adapter.out.persistence;

import com.andaru.ecommerce.promotion.domain.Reservation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "voucher_reservations")
class ReservationEntity {

	@Id
	@Column(name = "order_id")
	private UUID orderId;

	@Column(nullable = false, length = 32)
	private String code;

	@Column(name = "percent_off", nullable = false)
	private int percentOff;

	protected ReservationEntity() {}

	static ReservationEntity from(Reservation reservation) {
		var entity = new ReservationEntity();
		entity.orderId = reservation.orderId();
		entity.code = reservation.code();
		entity.percentOff = reservation.percentOff();
		return entity;
	}

	Reservation toDomain() {
		return new Reservation(orderId, code, percentOff);
	}
}

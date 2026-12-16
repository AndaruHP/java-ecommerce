package com.andaru.ecommerce.promotion.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.andaru.ecommerce.promotion.application.port.VoucherRepository;
import com.andaru.ecommerce.promotion.domain.Reservation;
import com.andaru.ecommerce.promotion.domain.Voucher;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.Test;

class PromotionServiceTest {

	@Test
	void reserveDecrementsQuota() {
		var repo = new MapRepo();
		var service = new PromotionService(repo);
		var orderId = UUID.randomUUID();
		var reserved = service.reserve(orderId, "save10");
		assertThat(reserved.percentOff()).isEqualTo(10);
		assertThat(repo.findByCode("SAVE10").orElseThrow().remaining()).isEqualTo(99);
		assertThat(service.reserve(orderId, "SAVE10").orderId()).isEqualTo(orderId);
		assertThat(repo.findByCode("SAVE10").orElseThrow().remaining()).isEqualTo(99);
	}

	@Test
	void unknownCodeIsRejected() {
		var service = new PromotionService(new MapRepo());
		assertThatThrownBy(() -> service.reserve(UUID.randomUUID(), "NOPE"))
				.isInstanceOf(VoucherRejectedException.class);
	}

	@Test
	void releaseReturnsQuota() {
		var repo = new MapRepo();
		var service = new PromotionService(repo);
		var orderId = UUID.randomUUID();
		service.reserve(orderId, "SAVE10");
		service.release(orderId);
		assertThat(repo.findByCode("SAVE10").orElseThrow().remaining()).isEqualTo(100);
		service.release(orderId);
		assertThat(repo.findByCode("SAVE10").orElseThrow().remaining()).isEqualTo(100);
	}

	@Test
	void exhaustedCodeIsRejected() {
		var repo = new MapRepo();
		repo.save(new Voucher("SAVE10", 10, 0));
		var service = new PromotionService(repo);
		assertThatThrownBy(() -> service.reserve(UUID.randomUUID(), "SAVE10"))
				.isInstanceOf(VoucherRejectedException.class);
	}

	static final class MapRepo implements VoucherRepository {

		private final ConcurrentHashMap<String, Voucher> byCode = new ConcurrentHashMap<>();
		private final ConcurrentHashMap<UUID, Reservation> byOrder = new ConcurrentHashMap<>();

		MapRepo() {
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
}

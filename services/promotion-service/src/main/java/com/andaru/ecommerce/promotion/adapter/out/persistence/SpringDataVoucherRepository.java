package com.andaru.ecommerce.promotion.adapter.out.persistence;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface SpringDataVoucherRepository extends JpaRepository<VoucherEntity, String> {

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select v from VoucherEntity v where v.code = :code")
	Optional<VoucherEntity> findLocked(@Param("code") String code);
}

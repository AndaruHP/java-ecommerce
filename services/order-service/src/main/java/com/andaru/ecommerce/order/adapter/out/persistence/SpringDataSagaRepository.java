package com.andaru.ecommerce.order.adapter.out.persistence;

import com.andaru.ecommerce.order.domain.Saga;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface SpringDataSagaRepository extends JpaRepository<SagaEntity, UUID> {

	@Query("select s from SagaEntity s where s.status = :status and s.deadlineAt <= :now")
	List<SagaEntity> findExpired(@Param("status") Saga.Status status, @Param("now") Instant now);
}

package com.andaru.ecommerce.order.adapter.out.persistence;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface SpringDataOutboxRepository extends JpaRepository<OutboxEntity, UUID> {

	@Query(
			value =
					"""
					SELECT * FROM outbox
					 WHERE published_at IS NULL
					 ORDER BY created_at
					 LIMIT :batch
					 FOR UPDATE SKIP LOCKED
					""",
			nativeQuery = true)
	List<OutboxEntity> lockUnpublished(@Param("batch") int batch);

	@Modifying
	@Query("update OutboxEntity o set o.publishedAt = :when where o.id = :id")
	void markPublished(@Param("id") UUID id, @Param("when") Instant when);
}

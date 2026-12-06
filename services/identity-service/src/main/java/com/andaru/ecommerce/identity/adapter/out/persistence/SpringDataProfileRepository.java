package com.andaru.ecommerce.identity.adapter.out.persistence;

import com.andaru.ecommerce.identity.domain.SellerStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataProfileRepository extends JpaRepository<ProfileEntity, UUID> {

	Optional<ProfileEntity> findByKeycloakSubject(String keycloakSubject);

	Optional<ProfileEntity> findByApplication_Id(UUID applicationId);

	List<ProfileEntity> findByApplication_Status(SellerStatus status);
}

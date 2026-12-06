package com.andaru.ecommerce.identity.adapter.out.persistence;

import com.andaru.ecommerce.identity.application.port.ProfileRepository;
import com.andaru.ecommerce.identity.domain.Profile;
import com.andaru.ecommerce.identity.domain.SellerStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
class JpaProfileRepository implements ProfileRepository {

	private final SpringDataProfileRepository spring;

	JpaProfileRepository(SpringDataProfileRepository spring) {
		this.spring = spring;
	}

	@Override
	public Profile save(Profile profile) {
		var entity = spring.findById(profile.id()).orElseGet(() -> ProfileEntity.from(profile));
		entity.replace(profile);
		return spring.save(entity).toDomain();
	}

	@Override
	public Optional<Profile> findByKeycloakSubject(String keycloakSubject) {
		return spring.findByKeycloakSubject(keycloakSubject).map(ProfileEntity::toDomain);
	}

	@Override
	public Optional<Profile> findBySellerApplicationId(UUID applicationId) {
		return spring.findByApplication_Id(applicationId).map(ProfileEntity::toDomain);
	}

	@Override
	public List<Profile> findBySellerStatus(SellerStatus status) {
		return spring.findByApplication_Status(status).stream().map(ProfileEntity::toDomain).toList();
	}
}

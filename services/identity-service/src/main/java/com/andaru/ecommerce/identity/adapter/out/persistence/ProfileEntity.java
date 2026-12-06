package com.andaru.ecommerce.identity.adapter.out.persistence;

import com.andaru.ecommerce.identity.domain.Profile;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "profiles")
class ProfileEntity {

	@Id
	private UUID id;

	@Column(name = "keycloak_subject", nullable = false, unique = true, length = 64)
	private String keycloakSubject;

	@Column(name = "display_name", nullable = false, length = 200)
	private String displayName;

	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@JoinColumn(name = "profile_id", nullable = false)
	private List<AddressEntity> addresses = new ArrayList<>();

	@OneToOne(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
	private SellerApplicationEntity application;

	protected ProfileEntity() {}

	static ProfileEntity from(Profile profile) {
		var entity = new ProfileEntity();
		entity.id = profile.id();
		entity.replace(profile);
		return entity;
	}

	void replace(Profile profile) {
		this.keycloakSubject = profile.keycloakSubject();
		this.displayName = profile.displayName();
		var have = addresses.stream().map(AddressEntity::id).collect(Collectors.toSet());
		for (var address : profile.addresses()) {
			if (!have.contains(address.id())) {
				addresses.add(AddressEntity.from(address));
			}
		}
		if (profile.sellerApplication() == null) {
			this.application = null;
		} else if (this.application == null) {
			this.application = SellerApplicationEntity.from(profile.sellerApplication(), this);
		} else {
			this.application.replace(profile.sellerApplication());
		}
	}

	Profile toDomain() {
		return new Profile(
				id,
				keycloakSubject,
				displayName,
				addresses.stream().map(AddressEntity::toDomain).toList(),
				application == null ? null : application.toDomain());
	}
}

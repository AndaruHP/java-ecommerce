package com.andaru.ecommerce.identity.adapter.out.persistence;

import com.andaru.ecommerce.identity.domain.SellerApplication;
import com.andaru.ecommerce.identity.domain.SellerStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "seller_applications")
class SellerApplicationEntity {

	@Id
	private UUID id;

	@OneToOne
	@JoinColumn(name = "profile_id", nullable = false, unique = true)
	private ProfileEntity profile;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private SellerStatus status;

	protected SellerApplicationEntity() {}

	static SellerApplicationEntity from(SellerApplication application, ProfileEntity profile) {
		var entity = new SellerApplicationEntity();
		entity.id = application.id();
		entity.profile = profile;
		entity.status = application.status();
		return entity;
	}

	void replace(SellerApplication application) {
		this.status = application.status();
	}

	SellerApplication toDomain() {
		return new SellerApplication(id, status);
	}
}

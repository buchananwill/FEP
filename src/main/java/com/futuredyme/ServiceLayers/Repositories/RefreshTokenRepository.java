package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.Entities.Auth.RefreshToken;

public interface RefreshTokenRepository extends EntityGraphJpaRepository<RefreshToken, Long> {
}
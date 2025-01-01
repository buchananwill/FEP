package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.Entities.Auth.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepository extends EntityGraphJpaRepository<RefreshToken, Long> {
  Optional<RefreshToken> findByToken(String token);
}
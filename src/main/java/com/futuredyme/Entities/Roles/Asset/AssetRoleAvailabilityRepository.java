package com.futuredyme.Entities.Roles.Asset;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface AssetRoleAvailabilityRepository extends EntityGraphJpaRepository<AssetRoleAvailability, Long>, JpaSpecificationExecutor<AssetRoleAvailability> {
    List<AssetRoleAvailability> findByAsset_IdIn(Collection<Long> ids);
}
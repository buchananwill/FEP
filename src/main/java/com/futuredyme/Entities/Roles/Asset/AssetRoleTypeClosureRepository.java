package com.futuredyme.Entities.Roles.Asset;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AssetRoleTypeClosureRepository extends EntityGraphJpaRepository<AssetRoleTypeClosure, Long>, JpaSpecificationExecutor<AssetRoleTypeClosure> {
}
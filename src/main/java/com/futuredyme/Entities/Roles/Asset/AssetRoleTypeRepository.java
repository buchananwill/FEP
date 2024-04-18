package com.futuredyme.Entities.Roles.Asset;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AssetRoleTypeRepository extends JpaRepository<AssetRoleType, Long>, JpaSpecificationExecutor<AssetRoleType> {
}
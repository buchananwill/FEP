package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTypeSuitability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AssetRoleWorkTypeSuitabilityRepository extends JpaRepository<AssetRoleTypeWorkTypeSuitability, Long>, JpaSpecificationExecutor<AssetRoleTypeWorkTypeSuitability> {
}
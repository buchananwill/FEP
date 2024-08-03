package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AssetRoleWorkTaskSuitabilityRepository extends JpaRepository<AssetRoleTypeWorkTaskTypeSuitability, Long>, JpaSpecificationExecutor<AssetRoleTypeWorkTaskTypeSuitability> {
}
package com.futuredyme.Data.Generic.Roles.Asset;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AssetRoleWorkTaskSuitabilityRepository extends JpaRepository<AssetRoleTypeWorkTaskTypeSuitability, Long>, JpaSpecificationExecutor<AssetRoleTypeWorkTaskTypeSuitability> {
}
package com.futuredyme.Data.Generic.Roles.Asset;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.history.RevisionRepository;

public interface AssetRoleWorkTaskSuitabilityRepository extends JpaRepository<AssetRoleWorkTaskSuitability, Long>, JpaSpecificationExecutor<AssetRoleWorkTaskSuitability> {
}
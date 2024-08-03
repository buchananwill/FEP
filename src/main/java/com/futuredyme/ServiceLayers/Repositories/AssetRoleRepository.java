package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Roles.Asset.AssetRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AssetRoleRepository extends JpaRepository<AssetRole, Long>, JpaSpecificationExecutor<AssetRole> {
}
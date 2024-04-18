package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Entities.Roles.Asset.AssetRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AssetRoleRepository extends JpaRepository<AssetRole, Long>, JpaSpecificationExecutor<AssetRole> {
}
package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AssetRoleTypeRepository extends JpaRepository<AssetRoleType, Long>, JpaSpecificationExecutor<AssetRoleType> {
    Optional<AssetRoleType> findByName(String name);

    List<AssetRoleType> findByNameIn(Collection<String> names);
}
package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Asset.AssetType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AssetTypeRepository extends JpaRepository<AssetType, Long>, JpaSpecificationExecutor<AssetType> {
    AssetType findByName(String name);
}
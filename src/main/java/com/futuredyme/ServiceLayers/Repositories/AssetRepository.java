package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Asset.AssetType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AssetRepository extends JpaRepository<Asset, Long>, JpaSpecificationExecutor<Asset> {
    List<Asset> findByType(AssetType assetType);

    List<Asset> findByTypeIn(Collection<AssetType> assetTypes);

    Optional<Asset> findByName(String name);
}
package com.futuredyme.Data.Generic.Physical.Asset;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    List<Asset> findByAssetType(AssetType assetType);

    List<Asset> findByAssetTypeIn(Collection<AssetType> assetTypes);

    Optional<Asset> findByName(String name);
}
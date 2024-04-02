package com.futuredyme.Data.Generic.Physical.Asset;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    List<Asset> findByType(AssetType assetType);

    List<Asset> findByTypeIn(Collection<AssetType> assetTypes);

    Optional<Asset> findByName(String name);
}
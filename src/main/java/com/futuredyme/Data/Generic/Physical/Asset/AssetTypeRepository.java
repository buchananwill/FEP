package com.futuredyme.Data.Generic.Physical.Asset;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetTypeRepository extends JpaRepository<AssetType, Long> {
    AssetType findByName(String name);
}
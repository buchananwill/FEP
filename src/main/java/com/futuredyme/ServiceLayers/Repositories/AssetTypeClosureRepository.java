package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Asset.AssetTypeClosure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AssetTypeClosureRepository extends JpaRepository<AssetTypeClosure, Long>, JpaSpecificationExecutor<AssetTypeClosure> {
}
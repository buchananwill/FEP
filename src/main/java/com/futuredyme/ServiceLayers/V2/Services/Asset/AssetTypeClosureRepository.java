package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Entities.Physical.Asset.AssetTypeClosure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AssetTypeClosureRepository extends JpaRepository<AssetTypeClosure, Long>, JpaSpecificationExecutor<AssetTypeClosure> {
}
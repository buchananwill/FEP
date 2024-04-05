package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Physical.Asset.AssetClosure;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetClosureRepository extends JpaRepository<AssetClosure, Long> {
}
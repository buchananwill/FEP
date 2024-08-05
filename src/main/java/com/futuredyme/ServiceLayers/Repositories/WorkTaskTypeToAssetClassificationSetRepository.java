package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.EntityViews.Asset.WorkTaskTypeToAssetClassificationSet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkTaskTypeToAssetClassificationSetRepository extends JpaRepository<WorkTaskTypeToAssetClassificationSet, Long> {
}
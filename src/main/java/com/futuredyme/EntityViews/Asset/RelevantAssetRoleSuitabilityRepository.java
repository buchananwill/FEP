package com.futuredyme.EntityViews.Asset;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface RelevantAssetRoleSuitabilityRepository extends EntityGraphJpaRepository<RelevantAssetRoleSuitability, RelevantAssetRoleSuitabilityId>, JpaSpecificationExecutor<RelevantAssetRoleSuitability> {
  List<RelevantAssetRoleSuitability> findByWorkTaskTypeIdIn(Collection<Long> workTaskTypeIds);
}
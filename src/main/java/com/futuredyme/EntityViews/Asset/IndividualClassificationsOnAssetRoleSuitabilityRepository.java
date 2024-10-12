package com.futuredyme.EntityViews.Asset;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface IndividualClassificationsOnAssetRoleSuitabilityRepository extends EntityGraphJpaRepository<IndividualClassificationsOnAssetRoleSuitability, Long>, JpaSpecificationExecutor<IndividualClassificationsOnAssetRoleSuitability> {
  List<IndividualClassificationsOnAssetRoleSuitability> findByWorkTaskTypeIdIn(Collection<Long> workTaskTypeIds);
}
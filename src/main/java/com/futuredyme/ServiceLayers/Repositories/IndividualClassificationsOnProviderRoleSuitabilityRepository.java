package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface IndividualClassificationsOnProviderRoleSuitabilityRepository extends EntityGraphJpaRepository<IndividualClassificationsOnProviderRoleSuitability, Long>, JpaSpecificationExecutor<IndividualClassificationsOnProviderRoleSuitability> {
  List<IndividualClassificationsOnProviderRoleSuitability> findByWorkTaskTypeIdIn(Collection<Long> workTaskTypeIds);

  List<IndividualClassificationsOnProviderRoleSuitability> findByWorkTaskTypeIndexIn(Collection<Integer> workTaskTypeIndices);
}
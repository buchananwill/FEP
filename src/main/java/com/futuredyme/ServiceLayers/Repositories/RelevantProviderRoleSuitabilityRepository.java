package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitabilityId;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface RelevantProviderRoleSuitabilityRepository extends EntityGraphJpaRepository<RelevantProviderRoleSuitability, RelevantProviderRoleSuitabilityId>, JpaSpecificationExecutor<RelevantProviderRoleSuitability> {
  List<RelevantProviderRoleSuitability> findByWorkTaskTypeIdAndProviderRoleTypeId(Long workTaskTypeId, Long providerRoleTypeId);

  List<RelevantProviderRoleSuitability> findById_ResourceRequirementItemIdIn(Collection<Long> resourceRequirementItemIds);

  List<RelevantProviderRoleSuitability> findByWorkTaskTypeIdIn(Collection<Long> workTaskTypeIds);
}
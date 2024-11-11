package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface ProviderRoleTypeWorkTaskTypeSuitabilityRepository extends JpaRepository<ProviderRoleTypeWorkTaskTypeSuitability, Long>, JpaSpecificationExecutor<ProviderRoleTypeWorkTaskTypeSuitability> {
    boolean existsByPartyAndWorkTaskTypeAndProviderRoleType(Party party, WorkTaskType workTaskType, ProviderRoleType providerRoleType);

    List<ProviderRoleTypeWorkTaskTypeSuitability> findByWorkTaskType_IdInAndProviderRoleType_IdInAndRatingGreaterThan(Collection<Long> ids, Collection<Long> ids1, Float rating);

    List<ProviderRoleTypeWorkTaskTypeSuitability> findByWorkTaskType_IdAndProviderRoleType_IdAndRatingGreaterThan(Long workTaskTypeId, Long providerRoleTypeId, Float rating);
}
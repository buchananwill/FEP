package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProviderRoleTypeWorkTaskTypeSuitabilityRepository extends JpaRepository<ProviderRoleTypeWorkTaskTypeSuitability, Long>, JpaSpecificationExecutor<ProviderRoleTypeWorkTaskTypeSuitability> {
    boolean existsByPartyAndWorkTaskTypeAndProviderRoleType(Party party, WorkTaskType workTaskType, ProviderRoleType providerRoleType);
}
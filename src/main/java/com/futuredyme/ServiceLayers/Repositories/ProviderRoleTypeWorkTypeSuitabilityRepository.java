package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProviderRoleTypeWorkTypeSuitabilityRepository extends JpaRepository<ProviderRoleTypeWorkTypeSuitability, Long>, JpaSpecificationExecutor<ProviderRoleTypeWorkTypeSuitability> {
    boolean existsByPartyAndWorkTypeAndProviderRoleType(Party party, WorkType workType, ProviderRoleType providerRoleType);

}
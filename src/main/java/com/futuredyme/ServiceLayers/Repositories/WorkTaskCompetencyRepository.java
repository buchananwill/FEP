package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTypeSuitability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkTaskCompetencyRepository extends JpaRepository<ProviderRoleTypeWorkTypeSuitability, Long>, JpaSpecificationExecutor<ProviderRoleTypeWorkTypeSuitability> {
}
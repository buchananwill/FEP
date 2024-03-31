package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkTaskCompetencyRepository extends JpaRepository<ProviderRoleTypeWorkTaskTypeSuitability, Long>, JpaSpecificationExecutor<ProviderRoleTypeWorkTaskTypeSuitability> {
}
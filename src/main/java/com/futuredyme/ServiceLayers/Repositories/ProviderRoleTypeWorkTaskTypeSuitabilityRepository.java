package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProviderRoleTypeWorkTaskTypeSuitabilityRepository extends JpaRepository<ProviderRoleTypeWorkTaskTypeSuitability, Long>, JpaSpecificationExecutor<ProviderRoleTypeWorkTaskTypeSuitability> {
}
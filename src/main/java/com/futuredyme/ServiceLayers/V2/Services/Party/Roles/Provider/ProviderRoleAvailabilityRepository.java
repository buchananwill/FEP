package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider;

import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProviderRoleAvailabilityRepository extends JpaRepository<ProviderRoleAvailability, Long>, JpaSpecificationExecutor<ProviderRoleAvailability> {
}
package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProviderRoleAvailabilityRepository extends JpaRepository<ProviderRoleAvailability, Long>, JpaSpecificationExecutor<ProviderRoleAvailability> {
}
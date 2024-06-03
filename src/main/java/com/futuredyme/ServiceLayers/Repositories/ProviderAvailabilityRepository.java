package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ProviderAvailabilityRepository extends JpaRepository<ProviderRoleAvailability, Long> {


    List<ProviderRoleAvailability> findProviderAvailabilitiesByProviderRole_Id(Long id);

    List<ProviderRoleAvailability> findByProviderRole_IdIn(Collection<Long> ids);
}
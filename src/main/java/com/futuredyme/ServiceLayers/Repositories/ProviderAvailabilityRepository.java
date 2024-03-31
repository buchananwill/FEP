package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Roles.Party.RoleAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ProviderAvailabilityRepository extends JpaRepository<RoleAvailability, Long> {


    List<RoleAvailability> findProviderAvailabilitiesByProviderRole_Id(Long id);

    List<RoleAvailability> findByProviderRole_IdIn(Collection<Long> ids);
}
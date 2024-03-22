package com.futuredyme.Data.Generic.Roles.Party;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface ProviderAvailabilityRepository extends JpaRepository<ProviderAvailability, Long> {


    List<ProviderAvailability> findProviderAvailabilitiesByProviderRole_Id(Long id);

    List<ProviderAvailability> findByProviderRole_IdIn(Collection<Long> ids);
}
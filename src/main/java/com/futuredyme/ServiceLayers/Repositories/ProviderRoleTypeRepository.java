package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProviderRoleTypeRepository extends JpaRepository<ProviderRoleType, Long> {
    ProviderRoleType findByName(String name);
}
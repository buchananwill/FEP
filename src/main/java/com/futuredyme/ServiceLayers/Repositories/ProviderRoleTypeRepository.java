package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProviderRoleTypeRepository extends JpaRepository<ProviderRoleType, Long>, JpaSpecificationExecutor<ProviderRoleType> {
    Optional<ProviderRoleType> findByName(String name);

    List<ProviderRoleType> findByNameIn(Collection<String> names);
}
package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Organization.OrganizationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrganizationTypeRepository extends JpaRepository<OrganizationType, Long>, JpaSpecificationExecutor<OrganizationType> {
    Optional<OrganizationType> findByName(String name);

    boolean existsByName(String name);

    List<OrganizationType> findByNameIn(Collection<String> names);

}
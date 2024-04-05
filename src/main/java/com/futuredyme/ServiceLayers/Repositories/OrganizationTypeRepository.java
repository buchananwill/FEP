package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Organization.OrganizationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrganizationTypeRepository extends JpaRepository<OrganizationType, Long> {
    Optional<OrganizationType> findByName(String name);

    boolean existsByName(String name);

}
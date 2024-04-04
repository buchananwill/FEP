package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Organization.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    Optional<Organization> findByName(String name);

    List<Organization> findByType_Name(String name);

    List<Organization> findByType_Id(Long id);
}
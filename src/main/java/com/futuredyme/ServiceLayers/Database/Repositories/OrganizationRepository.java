package com.futuredyme.ServiceLayers.Database.Repositories;

import com.futuredyme.Data.Generic.Party.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    Optional<Organization> findByName(String name);

    List<Organization> findByOrganizationType_Name(String name);

    List<Organization> findByOrganizationType_Id(Long id);
}
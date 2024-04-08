package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Organization.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Long>, JpaSpecificationExecutor<Organization> {
    Optional<Organization> findByName(String name);

    List<Organization> findByType_Name(String name);

    List<Organization> findByType_Id(Long id);
}
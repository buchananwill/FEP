package com.futuredyme.ServiceLayers.Database.Repositories;

import com.futuredyme.Data.Generic.Party.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    Optional<Organization> findByName(String name);
}
package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Organization.OrganizationType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationTypeRepository extends JpaRepository<OrganizationType, Long> {
}
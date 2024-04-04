package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.Entities.Party.Organization.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrganizationRelationshipRepository extends JpaRepository<OrganizationRelationship, Long> {
    List<OrganizationRelationship> findByParent(Organization parent);
}
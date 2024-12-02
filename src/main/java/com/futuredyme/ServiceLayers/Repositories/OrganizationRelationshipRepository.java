package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.Entities.Party.Organization.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface OrganizationRelationshipRepository extends JpaRepository<OrganizationRelationship, Long> {
    List<OrganizationRelationship> findByParent(Organization parent);

    List<OrganizationRelationship> findByChild_IdInAndParent_IdInAndDepth(Collection<Long> ids, Collection<Long> ids1, Integer depth);

    List<OrganizationRelationship> findByParent_IdInAndDepth(Collection<Long> ids, Integer depth);
}
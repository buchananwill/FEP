package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.MetaData.PartyRelationships.OrganizationRelationship;
import com.futuredyme.Data.Generic.Party.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrganizationRelationshipRepository extends JpaRepository<OrganizationRelationship, Long> {
    List<OrganizationRelationship> findByParent(Organization parent);
}
package com.futuredyme.Entities.Roles.Party;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PartyRoleRelationshipRepository extends EntityGraphJpaRepository<PartyRoleRelationship, Long>, JpaSpecificationExecutor<PartyRoleRelationship> {
}
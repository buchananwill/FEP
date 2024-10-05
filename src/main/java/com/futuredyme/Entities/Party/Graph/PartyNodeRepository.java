package com.futuredyme.Entities.Party.Graph;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.Entities.Party.Organization.Organization;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface PartyNodeRepository extends EntityGraphJpaRepository<PartyNode, Long>, JpaSpecificationExecutor<PartyNode> {

    @Query(value = "from PartyNode pn join " +
            "Organization o on pn.party = o " +
            "where o.name = :name")
    PartyNode getByOrganizationName(String name);

}
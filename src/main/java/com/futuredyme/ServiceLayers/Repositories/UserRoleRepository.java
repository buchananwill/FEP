package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Party.Graph.PartyNode;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, Long>, JpaSpecificationExecutor<UserRole> {
    @EntityGraph(value = UserRole.USER_ROLE, type = EntityGraph.EntityGraphType.LOAD)
    List<UserRole> findByName(String name);


    @EntityGraph(value = UserRole.USER_ROLE, type = EntityGraph.EntityGraphType.LOAD)
    @Query(value = "from UserRole ur " +
            "join Person p on ur.party = p " +
            "join PartyNode pn on pn.party = p " +
            "join PartyNodeRelationship pr on pr.child = pn " +
            "where pr.parent = :parentNode")
    List<UserRole> getByParentNode(PartyNode parentNode);
}
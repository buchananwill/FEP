package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Data.Generic.Roles.Party.UserRole.UserRole;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, Long> {
    @EntityGraph(value = UserRole.USER_PARTY_ROLE_GRAPH, type = EntityGraph.EntityGraphType.LOAD)
    List<UserRole> findByName(String name);
}
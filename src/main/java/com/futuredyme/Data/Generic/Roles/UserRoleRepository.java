package com.futuredyme.Data.Generic.Roles;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.history.RevisionRepository;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, Long>, RevisionRepository<UserRole, Long, Integer> {
    @EntityGraph(value = UserRole.USER_PARTY_ROLE_GRAPH, type = EntityGraph.EntityGraphType.LOAD)
    List<UserRole> findByName(String name);
}
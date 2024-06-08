package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface UserRoleRepository extends JpaRepository<UserRole, Long>, JpaSpecificationExecutor<UserRole> {
    @EntityGraph(value = UserRole.USER_ROLE, type = EntityGraph.EntityGraphType.LOAD)
    List<UserRole> findByName(String name);
}
package com.futuredyme.Entities.Roles.Party.UserRole;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserRoleTypeClosureRepository extends EntityGraphJpaRepository<UserRoleTypeClosure, Long>, JpaSpecificationExecutor<UserRoleTypeClosure> {
}
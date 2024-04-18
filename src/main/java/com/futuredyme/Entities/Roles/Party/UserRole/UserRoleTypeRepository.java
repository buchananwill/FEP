package com.futuredyme.Entities.Roles.Party.UserRole;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserRoleTypeRepository extends JpaRepository<UserRoleType, Long>, JpaSpecificationExecutor<UserRoleType> {
}
package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserRoleTypeRepository extends JpaRepository<UserRoleType, Long>, JpaSpecificationExecutor<UserRoleType> {
    UserRoleType findByName(String name);
}
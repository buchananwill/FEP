package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.EntityViews.Party.UserRoleView;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserRoleViewRepository extends EntityGraphJpaRepository<UserRoleView, Long>, JpaSpecificationExecutor<UserRoleView> {
}
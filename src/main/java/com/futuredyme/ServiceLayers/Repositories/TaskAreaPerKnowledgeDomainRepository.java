package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.EntityViews.TaskAreaPerKnowledgeDomain;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskAreaPerKnowledgeDomainRepository extends EntityGraphJpaRepository<TaskAreaPerKnowledgeDomain, Long>, JpaSpecificationExecutor<TaskAreaPerKnowledgeDomain> {
}
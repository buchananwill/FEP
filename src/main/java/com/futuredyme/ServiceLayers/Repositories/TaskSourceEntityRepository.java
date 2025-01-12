package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.Entities.Metrics.TaskSourceEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskSourceEntityRepository extends EntityGraphJpaRepository<TaskSourceEntity, Long>, JpaSpecificationExecutor<TaskSourceEntity> {
}
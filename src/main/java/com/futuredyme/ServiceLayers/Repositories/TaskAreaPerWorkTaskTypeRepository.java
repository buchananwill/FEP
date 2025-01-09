package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.EntityViews.TaskAreaPerWorkType;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskAreaPerWorkTaskTypeRepository extends EntityGraphJpaRepository<TaskAreaPerWorkType, Long>, JpaSpecificationExecutor<TaskAreaPerWorkType> {
}
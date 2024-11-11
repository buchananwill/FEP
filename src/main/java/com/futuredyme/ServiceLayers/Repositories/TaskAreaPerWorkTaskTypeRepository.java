package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.EntityViews.TaskAreaPerWorkTaskType;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskAreaPerWorkTaskTypeRepository extends EntityGraphJpaRepository<TaskAreaPerWorkTaskType, Long>, JpaSpecificationExecutor<TaskAreaPerWorkTaskType> {
}
package com.futuredyme.EntityViews;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskAreaPerWorkTaskTypeRepository extends EntityGraphJpaRepository<TaskAreaPerWorkTaskType, Long>, JpaSpecificationExecutor<TaskAreaPerWorkTaskType> {
}
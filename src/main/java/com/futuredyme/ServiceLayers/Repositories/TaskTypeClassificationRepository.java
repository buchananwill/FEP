package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeClassification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface TaskTypeClassificationRepository extends EntityGraphJpaRepository<TaskTypeClassification, Long>, JpaSpecificationExecutor<TaskTypeClassification> {

    @EntityGraph(TaskTypeClassification.WITHOUT_WORK_TASK_TYPE_ITEMS)
    List<TaskTypeClassification> findByFeasibilityReport_Id(Long id);
}
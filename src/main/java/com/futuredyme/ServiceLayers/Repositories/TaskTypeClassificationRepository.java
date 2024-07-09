package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeClassification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskTypeClassificationRepository extends JpaRepository<TaskTypeClassification, Long>, JpaSpecificationExecutor<TaskTypeClassification> {
}
package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeFeasibility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskTypeClassificationFeasibilityRepository extends JpaRepository<TaskTypeFeasibility, Long>, JpaSpecificationExecutor<TaskTypeFeasibility> {
}
package com.futuredyme.Entities.Scheduling.Series.Project;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkProjectSeriesAssignmentRepository extends JpaRepository<WorkProjectSeriesAssignment, Long>, JpaSpecificationExecutor<WorkProjectSeriesAssignment> {
}
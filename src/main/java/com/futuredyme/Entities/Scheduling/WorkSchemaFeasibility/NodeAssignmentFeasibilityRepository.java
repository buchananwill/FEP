package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NodeAssignmentFeasibilityRepository extends JpaRepository<NodeAssignmentFeasibility, Long>, JpaSpecificationExecutor<NodeAssignmentFeasibility> {
}
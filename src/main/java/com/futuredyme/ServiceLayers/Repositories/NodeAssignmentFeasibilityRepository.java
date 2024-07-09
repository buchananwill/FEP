package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.NodeAssignmentFeasibility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NodeAssignmentFeasibilityRepository extends JpaRepository<NodeAssignmentFeasibility, Long>, JpaSpecificationExecutor<NodeAssignmentFeasibility> {
}
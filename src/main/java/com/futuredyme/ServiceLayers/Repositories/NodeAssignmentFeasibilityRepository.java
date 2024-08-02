package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.NodeAssignmentFeasibility;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

    public interface NodeAssignmentFeasibilityRepository extends JpaRepository<NodeAssignmentFeasibility, Long>, JpaSpecificationExecutor<NodeAssignmentFeasibility> {

        @EntityGraph(value = NodeAssignmentFeasibility.GRAPH)
        List<NodeAssignmentFeasibility> findByFeasibilityReport_Id(Long id);
    }
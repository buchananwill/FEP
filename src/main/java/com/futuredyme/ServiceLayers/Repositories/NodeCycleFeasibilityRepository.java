package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.NodeCycleFeasibility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface NodeCycleFeasibilityRepository extends JpaRepository<NodeCycleFeasibility, Long>, JpaSpecificationExecutor<NodeCycleFeasibility> {
}
package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface WorkSeriesBundleAssignmentRepository extends JpaRepository<WorkSchemaNodeAssignment, Long>, JpaSpecificationExecutor<WorkSchemaNodeAssignment> {
    List<WorkSchemaNodeAssignment> findByOrganization_IdIn(Collection<Long> ids);

    List<WorkSchemaNodeAssignment> findByWorkSeriesSchemaBundleIsNotNull();
}
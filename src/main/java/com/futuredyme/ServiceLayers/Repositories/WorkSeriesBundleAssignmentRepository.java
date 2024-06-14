package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.lang.Nullable;

import java.util.Collection;
import java.util.List;

public interface WorkSeriesBundleAssignmentRepository extends JpaRepository<WorkSeriesBundleAssignment, Long>, JpaSpecificationExecutor<WorkSeriesBundleAssignment> {
    List<WorkSeriesBundleAssignment> findByOrganization_IdIn(Collection<Long> ids);

    List<WorkSeriesBundleAssignment> findByWorkSeriesSchemaBundleIsNotNull();
}
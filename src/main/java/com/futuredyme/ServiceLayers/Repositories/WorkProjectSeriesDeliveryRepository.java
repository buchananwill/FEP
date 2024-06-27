package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface WorkProjectSeriesDeliveryRepository extends JpaRepository<WorkSchemaNodeAssignment, Long> {
    List<WorkSchemaNodeAssignment> findByOrganization_IdIn(Collection<Long> ids);
}
package com.futuredyme.ServiceLayers.Repositories;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaClosure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkSchemaClosureRepository extends JpaRepository<WorkSchemaClosure, Long>, JpaSpecificationExecutor<WorkSchemaClosure> {
}
package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkSchemaNodeRepository extends JpaRepository<WorkSchemaNode, Long>, JpaSpecificationExecutor<WorkSchemaNode> {
}
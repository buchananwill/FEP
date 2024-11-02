package com.futuredyme.ServiceLayers.Repositories;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeManualDefinition;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface WorkSchemaNodeManualDefinitionRepository extends EntityGraphJpaRepository<WorkSchemaNodeManualDefinition, String>, JpaSpecificationExecutor<WorkSchemaNodeManualDefinition> {
}
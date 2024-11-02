package com.futuredyme.EntityViews.WorkSchemaNode;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.ChildrenCollectionType;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

/**
 * DTO for {@link WorkSchemaNodeManualDefinition}
 */
public record WorkSchemaNodeManualDefinitionDto(
        @Size(max = 63) String name,
        ChildrenCollectionType childrenAs,
        Float dominanceFactor,
        Float priority,
        @Size(max = 255) String taskTypeName,
        @Size(max = 255) String knowledgeDomainName,
        @Size(max = 255) String knowledgeLevelName,
        String allocationList,
        @Size(max = 63) String parentNodeName
) implements Serializable {
}
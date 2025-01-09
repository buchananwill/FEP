package com.futuredyme.Dto;

import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.ChildrenCollectionType;
import com.futuredyme.EntityViews.WorkSchemaNode.AutoNodeType;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeManualDefinition;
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
        @Size(max = 255) String workTypeCategory,
        @Size(max = 255) String knowledgeDomainName,
        @Size(max = 255) String knowledgeLevelName,
        String allocationList,
        @Size(max = 63) String parentNodeName,
        AutoNodeType auto
) implements Serializable, HasName {
    @Override
    public String getName() {
        return name;
    }
}
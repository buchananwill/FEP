package com.futuredyme.EntityViews.WorkSchemaNode;

import jakarta.validation.constraints.Size;

import java.io.Serializable;

/**
 * DTO for {@link WorkSchemaNodeManualDefinition}
 */
public record WorkSchemaNodeManualDefinitionDto(@Size(max = 63) String name, Object childrenAs, Float dominanceFactor,
                                                Float priority, @Size(max = 255) String taskTypeName,
                                                @Size(max = 255) String knowledgeDomainName,
                                                @Size(max = 255) String knowledgeLevelName, String allocationList,
                                                @Size(max = 63) String parentNodeName) implements Serializable {
}
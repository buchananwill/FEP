package com.futuredyme.Dto;

import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.util.List;

/**
 * DTO for {@link com.futuredyme.EntityViews.Party.OrganizationWorkHierarchy}
 */
public record OrganizationWorkHierarchyDto(@Size(max = 255) String name, @Size(max = 255) String typeName,
                                           String parentNames,
                                           @Size(max = 63) String workSchemaNodeName) implements Serializable, HasParentNameStringList {
    @Override
    public String getName() {
        return name;
    }

    @Override
    public List<String> getParentNames() {
        return MappingFunctions.parseCsvToStringList(parentNames);
    }
}
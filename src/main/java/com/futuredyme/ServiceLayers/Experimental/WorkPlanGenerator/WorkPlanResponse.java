package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import com.futuredyme.Dto.OrganizationWorkHierarchyDto;
import com.futuredyme.Dto.WorkSchemaNodeManualDefinitionDto;

import java.util.List;

public record WorkPlanResponse(List<OrganizationWorkHierarchyDto> organizations, List<WorkSchemaNodeManualDefinitionDto> workSchemaNodes) {
}

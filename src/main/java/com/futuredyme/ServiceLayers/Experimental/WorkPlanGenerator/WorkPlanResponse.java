package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.GenericNestedDto;

import java.util.Map;

public record WorkPlanResponse(GraphDto<OrganizationDto> organizations, Map<Long, GenericNestedDto<WorkSchemaNodeDto>> workSchemaNodeRoots) {
}

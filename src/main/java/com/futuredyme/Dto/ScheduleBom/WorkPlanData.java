package com.futuredyme.Dto.ScheduleBom;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.EntityViews.WorkSchemaNode.ParallelWpsNeededForCarouselOptionDto;

import java.util.List;
import java.util.Map;

public class WorkPlanData {

    private final GraphDto<OrganizationDto> organizationDtoGraphDto;
    private final Map<Long, ParallelWpsNeededForCarouselOptionDto> workSchemaNodeIdToCarouselOptionDataMap;
    private final List<GenericNestedDto<WorkSchemaNode>> workSchemaNodeRoots;

    public WorkPlanData(GraphDto<OrganizationDto> organizationDtoGraphDto, Map<Long, ParallelWpsNeededForCarouselOptionDto> workSchemaNodeIdToCarouselOptionDataMap, List<GenericNestedDto<WorkSchemaNode>> workSchemaNodeRoots) {
        this.organizationDtoGraphDto = organizationDtoGraphDto;
        this.workSchemaNodeIdToCarouselOptionDataMap = workSchemaNodeIdToCarouselOptionDataMap;
        this.workSchemaNodeRoots = List.copyOf(workSchemaNodeRoots);
    }
}

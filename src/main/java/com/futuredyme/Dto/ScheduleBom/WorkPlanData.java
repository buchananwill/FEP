package com.futuredyme.Dto.ScheduleBom;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.EntityViews.WorkSchemaNode.ParallelWpsNeededForCarouselOptionDto;
import lombok.Getter;

import java.util.*;
import java.util.stream.Collectors;

@Getter
public class WorkPlanData {


    private final GraphDto<OrganizationWorkPlanDto> organizationDtoGraphDto;
    private final Map<Long, ParallelWpsNeededForCarouselOptionDto> workSchemaNodeIdToCarouselOptionDataMap;
    private final Map<Long, GenericNestedDto<WorkSchemaNodeDto>> workSchemaNodeRoots;
    private List<Long> schemaIdListCache = null;

    public WorkPlanData(GraphDto<OrganizationWorkPlanDto> organizationDtoGraphDto, Map<Long, ParallelWpsNeededForCarouselOptionDto> workSchemaNodeIdToCarouselOptionDataMap, Map<Long, GenericNestedDto<WorkSchemaNodeDto>> workSchemaNodeRoots) {
        this.organizationDtoGraphDto = organizationDtoGraphDto;
        this.workSchemaNodeIdToCarouselOptionDataMap = workSchemaNodeIdToCarouselOptionDataMap;
        this.workSchemaNodeRoots = Map.copyOf(workSchemaNodeRoots);
    }

    @JsonIgnore
    public List<Long> getWorkProjectSeriesSchemaIdList() {
        if (schemaIdListCache == null) {
            schemaIdListCache = workSchemaNodeRoots.values().stream().map(this::flattenToList).flatMap(Collection::stream).map(GenericNestedDto::data).map(WorkSchemaNodeDto::getWorkProjectSeriesSchemaId).filter(Objects::nonNull).distinct().toList();
        }
        return schemaIdListCache;
    }

    @JsonIgnore
    private List<GenericNestedDto<WorkSchemaNodeDto>> flattenToList(GenericNestedDto<WorkSchemaNodeDto> workSchemaNodeDtoGenericNestedDto) {
        List<GenericNestedDto<WorkSchemaNodeDto>> collected = workSchemaNodeDtoGenericNestedDto.children().stream().map(this::flattenToList).flatMap(Collection::stream).collect(Collectors.toCollection(ArrayList::new));
        collected.add(workSchemaNodeDtoGenericNestedDto);
        return collected;
    }

    public List<OrganizationWorkPlanDto> getOrganizationRoots() {
        return null; // todo: IMPLEMENT
    }
}

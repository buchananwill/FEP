package com.futuredyme.Dto.ScheduleBom;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Dto.Generic.Graph.ClosureDto;
import com.futuredyme.Dto.Generic.Graph.DataNodeDto;
import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.EntityViews.WorkSchemaNode.ParallelWpsNeededForCarouselOptionDto;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class WorkPlanData {


    @Getter
    private final GraphDto<OrganizationWorkPlanDto> organizationDtoGraphDto;
    @Getter
    private final Map<Long, ParallelWpsNeededForCarouselOptionDto> workSchemaNodeIdToCarouselOptionDataMap;
    @Getter
    private final Map<Long, GenericNestedDto<WorkSchemaNodeDto>> workSchemaNodeRoots;
    private List<Long> schemaIdListCache = null;
    private Map<Long, List<OrganizationWorkPlanDto>> parentToChildMapCache = null;
    private Map<Long, DataNodeDto<OrganizationWorkPlanDto>> idToDataNodeDtoMap;
    private Map<Long, OrganizationWorkPlanDto> childIdToFurthestRootMap = new HashMap<>();

    public WorkPlanData(GraphDto<OrganizationWorkPlanDto> organizationDtoGraphDto, Map<Long, ParallelWpsNeededForCarouselOptionDto> workSchemaNodeIdToCarouselOptionDataMap, Map<Long, GenericNestedDto<WorkSchemaNodeDto>> workSchemaNodeRoots) {
        this.organizationDtoGraphDto = organizationDtoGraphDto;
        this.workSchemaNodeIdToCarouselOptionDataMap = workSchemaNodeIdToCarouselOptionDataMap;
        this.workSchemaNodeRoots = Map.copyOf(workSchemaNodeRoots);
    }

    @JsonIgnore
    public List<Long> getWorkProjectSeriesSchemaIdList() {
        if (schemaIdListCache == null) {
            schemaIdListCache = getWorkSchemaNodeDtoStream().map(WorkSchemaNodeDto::getWorkProjectSeriesSchemaId).filter(Objects::nonNull).distinct().toList();
        }
        return schemaIdListCache;
    }

    private @NotNull Stream<WorkSchemaNodeDto> getWorkSchemaNodeDtoStream() {
        return workSchemaNodeRoots.values().stream().map(this::flattenToList).flatMap(Collection::stream).map(GenericNestedDto::data);
    }


    private List<GenericNestedDto<WorkSchemaNodeDto>> flattenToList(GenericNestedDto<WorkSchemaNodeDto> workSchemaNodeDtoGenericNestedDto) {
        List<GenericNestedDto<WorkSchemaNodeDto>> collected = workSchemaNodeDtoGenericNestedDto.children()
                .stream()
                .map(this::flattenToList)
                .flatMap(Collection::stream)
                .collect(Collectors.toCollection(ArrayList::new));
        collected.add(workSchemaNodeDtoGenericNestedDto);
        return collected;
    }

    private Map<Long, List<OrganizationWorkPlanDto>> getParentToChildMap() {
        if (parentToChildMapCache == null) {
            parentToChildMapCache = new HashMap<>();
            idToDataNodeDtoMap = MappingFunctions.mapIdsToEntities(organizationDtoGraphDto.nodes());
            for (ClosureDto closureDto : organizationDtoGraphDto.closureDtos()) {
                DataNodeDto<OrganizationWorkPlanDto> parent = idToDataNodeDtoMap.get(closureDto.getSource());
                DataNodeDto<OrganizationWorkPlanDto> child = idToDataNodeDtoMap.get(closureDto.getTarget());
                parentToChildMapCache.computeIfAbsent(parent.getId(), k -> new ArrayList<>()).add(child.data());
            }
        }
        return parentToChildMapCache;
    }

    public OrganizationWorkPlanDto getFurthestRoot(OrganizationWorkPlanDto org1) {
        return childIdToFurthestRootMap.computeIfAbsent(org1.getId(), this::computeFurthestRoot);
    }

    private OrganizationWorkPlanDto computeFurthestRoot(Long childId) {
        // TODO: Implement this by building an actual JGraphT graph in this class, which can answer all my graph queries.
        return null;
    }

    public int getRelativeGeneration(OrganizationWorkPlanDto owner1, OrganizationWorkPlanDto owner2) {
        // TODO: Implement this with JGraphT.
        return 0;
    }

    public List<OrganizationWorkPlanDto> getChildren(Long id) {
        return getParentToChildMap().getOrDefault(id, new ArrayList<>());
    }
    @JsonIgnore
    public List<WorkSchemaNodeDto> getAllWorkSchemaNodes() {
        return getWorkSchemaNodeDtoStream().distinct().toList();
    }
}

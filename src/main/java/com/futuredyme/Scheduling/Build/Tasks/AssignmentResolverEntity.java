package com.futuredyme.Scheduling.Build.Tasks;

import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.Dto.StaticDeliveryAllocationItemDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.*;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.*;
import com.futuredyme.Scheduling.TaskSources.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Supplier;

public class AssignmentResolverEntity implements AssignmentResolver<Supplier<Long>> {

    private final AllocationCostFunctionGenerator costFunctionGenerator;
    private final Map<Long, List<StaticDeliveryAllocationItemDto>> workProjectSeriesSchemaIdToStaticAllocationMap;
    private final Map<Long, GenericNestedDto<WorkSchemaNodeDto>> workSchemaNodeDtoMap;
    private final AllocationContext allocationContext;

    public AssignmentResolverEntity(
            Map<Long, GenericNestedDto<WorkSchemaNodeDto>> workSchemaNodeDtoMap,
            AllocationContext allocationContext, CostFunctionFactory costFunctionGeneratorParam, Map<Long, List<StaticDeliveryAllocationItemDto>> workProjectSeriesSchemaIdToStaticAllocationMap) {
        this.workSchemaNodeDtoMap = workSchemaNodeDtoMap;
        this.allocationContext = allocationContext;
        costFunctionGenerator = costFunctionGeneratorParam;
        this.workProjectSeriesSchemaIdToStaticAllocationMap = workProjectSeriesSchemaIdToStaticAllocationMap;
    }


    @Override
    public List<WorkSchemaNodeTaskSource> apply(@NotNull Supplier<Long> workSchemaNodeIdSupplier) {
        return Optional.ofNullable(workSchemaNodeIdSupplier.get()).map(workSchemaNodeDtoMap::get).map(WorkSchemaNodeDtoResolver::new).map(r -> r.resolve(this::createFactory, allocationContext, new WorkSchemaNodeResolutionState(WorkSchemaNodeType.OPEN))).orElse(new ArrayList<>());
    }

    private WorkProjectSeriesFactory createFactory(WorkSchemaNodeDto workSchemaNode) {
        WorkProjectSeriesSchemaDto workProjectSeriesSchemaDto = allocationContext.getWorkProjectSeriesSchemaDto(workSchemaNode.getWorkProjectSeriesSchemaId());
        List<DeliveryAllocationDto> deliveryAllocations = new ArrayList<>(workProjectSeriesSchemaDto.deliveryAllocations().values());
        deliveryAllocations.sort(Comparator.comparing(DeliveryAllocationDto::deliveryAllocationSize).reversed());
        List<StaticDeliveryAllocationItemDto> staticDeliveryAllocationItemDtos = workProjectSeriesSchemaIdToStaticAllocationMap.getOrDefault(workSchemaNode.getWorkProjectSeriesSchemaId(), new ArrayList<>());
        WorkProjectSeriesFactory workProjectSeriesFactory = new WorkProjectSeriesFactory(workProjectSeriesSchemaDto, workSchemaNode, allocationContext, staticDeliveryAllocationItemDtos, deliveryAllocations);
        workProjectSeriesFactory.setAllocationCostFunctionGenerator(this.costFunctionGenerator);
        return workProjectSeriesFactory;
    }



}

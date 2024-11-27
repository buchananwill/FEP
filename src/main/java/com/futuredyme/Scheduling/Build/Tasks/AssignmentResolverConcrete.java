package com.futuredyme.Scheduling.Build.Tasks;

import com.futuredyme.Dto.Generic.Secondary.DeliveryAllocationDto;
import com.futuredyme.Dto.StaticDeliveryAllocationItemDto;
import com.futuredyme.Entities.Schedule.CostParameter;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import com.futuredyme.Scheduling.Build.Boxes.TimetableQueryProducer;
import com.futuredyme.Scheduling.Cache.AllocationData;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.Cache.TimetableQuery;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.*;
import com.futuredyme.Scheduling.TaskSources.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;

public class AssignmentResolverConcrete implements AssignmentResolver {

    private final SchedulingWorkProjectSeriesCache workProjectSeriesCache;

    private final Schedule schedule;

    private final TimetableQuery timetableQuery;
    private final AllocationCostFunctionGenerator costFunctionGenerator;
    private final Function<Long, Optional<WorkSchemaNode>> idToWorkSchemaNodeFunction;
    private final AllocationContext allocationContext;

    public AssignmentResolverConcrete(
            @NotNull SchedulingWorkProjectSeriesCache workProjectSeriesCache,
            @NotNull Schedule schedule,
            TimetableQueryProducer timetableQueryProducer,
            Map<ResourceType, ResourceFlowQueryHandler> resourceFlowQueryHandler, Function<Long, Optional<WorkSchemaNode>> idToWorkSchemaNodeFunction
    ) {
        this.workProjectSeriesCache = workProjectSeriesCache;
        this.schedule = schedule;
        this.idToWorkSchemaNodeFunction = idToWorkSchemaNodeFunction;
        timetableQuery = timetableQueryProducer.apply(schedule.getCycle().getId());
        allocationContext = new AllocationData(workProjectSeriesCache, timetableQuery, resourceFlowQueryHandler);
        costFunctionGenerator = new CostFunctionFactory(allocationContext, getCreators(schedule));
    }


    @Override
    public List<WorkSchemaNodeTaskSource> apply(@NotNull WorkSchemaNodeAssignment workSchemaNodeAssignment) {
        return Optional.ofNullable(workSchemaNodeAssignment.getWorkSchemaNodeId()).flatMap(idToWorkSchemaNodeFunction).map(wsn -> wsn.resolve(this::createFactory, allocationContext)).orElse(new ArrayList<>());
    }

    private WorkProjectSeriesFactory createFactory(WorkProjectSeriesSchema workProjectSeriesSchema, WorkSchemaNode workSchemaNode) {
        List<DeliveryAllocationDto> deliveryAllocations = workProjectSeriesSchema.getDeliveryAllocations().stream().map(DeliveryAllocation::convertToDto).toList();
        List<StaticDeliveryAllocationItemDto> staticDeliveryAllocationItemDtos = workProjectSeriesSchema.getStaticDeliveryAllocationItemDtos(allocationContext.getCycleId());
        WorkProjectSeriesFactory workProjectSeriesFactory = new WorkProjectSeriesFactory(workProjectSeriesSchema.convertToDto(), workSchemaNode.convertToDto(), allocationContext, staticDeliveryAllocationItemDtos, deliveryAllocations);
        workProjectSeriesFactory.setAllocationCostFunctionGenerator(this.costFunctionGenerator);
        return workProjectSeriesFactory;
    }

    private List<CostFunctionCreator> getCreators(@NotNull Schedule schedule) {
        CostFunctionCreatorFactory costFunctionCreatorFactory = new CostFunctionCreatorFactory();
        List<String> costFunctionKeys = schedule.getCostParameters().stream().sorted(Comparator.comparing(CostParameter::getPosition)).map(CostParameter::getName).toList();
        return costFunctionCreatorFactory.create(costFunctionKeys);
    }

}

package com.futuredyme.Scheduling.Build.Tasks;

import com.futuredyme.Entities.Schedule.CostParameter;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Sandbox.ResourceFlowQueries.ResourceFlowQueryHandler;
import com.futuredyme.Scheduling.Build.Boxes.TimetableQueryProducer;
import com.futuredyme.Scheduling.Cache.AllocationData;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.Cache.TimetableQuery;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.*;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime.CaptiveTimeCostFunction;
import com.futuredyme.Scheduling.TaskSources.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class AssignmentResolverConcrete implements AssignmentResolver {

    private final SchedulingWorkProjectSeriesCache workProjectSeriesCache;

    private final Schedule schedule;

    private final TimetableQuery timetableQuery;
    private final AllocationCostFunctionGenerator costFunctionGenerator;
    private final ResourceFlowQueryHandler resourceFlowQueryHandler;

    public AssignmentResolverConcrete(
            @NotNull SchedulingWorkProjectSeriesCache workProjectSeriesCache,
            @NotNull Schedule schedule,
            TimetableQueryProducer timetableQueryProducer, ResourceFlowQueryHandler resourceFlowQueryHandler
    ) {
        this.workProjectSeriesCache = workProjectSeriesCache;
        this.schedule = schedule;
        this.resourceFlowQueryHandler = resourceFlowQueryHandler;
        timetableQuery = timetableQueryProducer.apply(schedule.getCycle().getId());
        costFunctionGenerator = new CostFunctionFactory(new AllocationData(workProjectSeriesCache, timetableQuery, resourceFlowQueryHandler), getCreators(schedule));
    }


    @Override
    public List<WorkSchemaNodeTaskSource> apply(@NotNull WorkSchemaNodeAssignment workSchemaNodeAssignment) {
        return Optional.ofNullable(workSchemaNodeAssignment.getWorkSchemaNode()).map(wsn -> wsn.resolve(this::createFactory)).orElse(new ArrayList<>());
    }

    private WorkProjectSeriesFactory createFactory(WorkProjectSeriesSchema workProjectSeriesSchema, WorkSchemaNode workSchemaNode) {
        WorkProjectSeriesFactory workProjectSeriesFactory = new WorkProjectSeriesFactory(workProjectSeriesSchema, workProjectSeriesCache, timetableQuery, schedule, workSchemaNode);
        workProjectSeriesFactory.setAllocationCostFunctionGenerator(this.costFunctionGenerator);
        return workProjectSeriesFactory;
    }

    private List<CostFunctionCreator> getCreators(@NotNull Schedule schedule) {
        CostFunctionCreatorFactory costFunctionCreatorFactory = new CostFunctionCreatorFactory();
        List<String> costFunctionKeys = schedule.getCostParameters().stream().sorted(Comparator.comparing(CostParameter::getPosition)).map(CostParameter::getName).toList();
        return costFunctionCreatorFactory.create(costFunctionKeys);
    }

}

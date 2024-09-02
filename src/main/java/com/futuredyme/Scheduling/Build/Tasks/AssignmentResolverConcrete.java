package com.futuredyme.Scheduling.Build.Tasks;

import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Scheduling.Build.Boxes.TimetableQueryProducer;
import com.futuredyme.Scheduling.Build.Jank.WorkTaskTypeBandwidthLimitSource;
import com.futuredyme.Scheduling.Cache.AllocationData;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.Cache.TimetableQuery;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CachedDataCostFunctionCreator;
import com.futuredyme.Scheduling.TaskSources.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AssignmentResolverConcrete implements AssignmentResolver {

    private final SchedulingWorkProjectSeriesCache workProjectSeriesCache;

    private final Schedule schedule;

    private final TimetableQuery timetableQuery;
    private final AllocationCostFunctionGenerator costFunctionGenerator;

    public AssignmentResolverConcrete(@NotNull SchedulingWorkProjectSeriesCache workProjectSeriesCache, @NotNull Schedule schedule, TimetableQueryProducer timetableQueryProducer, @NotNull WorkTaskTypeBandwidthLimitSource bandwidthLimitSource) {
        this.workProjectSeriesCache = workProjectSeriesCache;
        this.schedule = schedule;
        timetableQuery = timetableQueryProducer.apply(schedule.getCycle().getId());
        costFunctionGenerator = new CachedDataCostFunctionCreator(new AllocationData(workProjectSeriesCache, timetableQuery, bandwidthLimitSource ));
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

}

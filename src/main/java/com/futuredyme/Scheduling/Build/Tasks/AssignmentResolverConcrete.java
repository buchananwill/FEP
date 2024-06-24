package com.futuredyme.Scheduling.Build.Tasks;

import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Scheduling.Build.Boxes.TimetableQueryProducer;
import com.futuredyme.Scheduling.Build.Jank.WorkTaskTypeBandwidthLimitSource;
import com.futuredyme.Scheduling.Cache.AllocationData;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.Cache.TimetableQuery;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.CachedAllocationDataAggregatorFunction;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class AssignmentResolverConcrete implements AssignmentResolver {

    private final SchedulingWorkProjectSeriesCache workProjectSeriesCache;

    private final Schedule schedule;

    private final TimetableQuery timetableQuery;
    private final AllocationCostFunctionGenerator costFunctionGenerator;

    public AssignmentResolverConcrete(@NotNull SchedulingWorkProjectSeriesCache workProjectSeriesCache, @NotNull Schedule schedule, TimetableQueryProducer timetableQueryProducer, @NotNull WorkTaskTypeBandwidthLimitSource bandwidthLimitSource) {
        this.workProjectSeriesCache = workProjectSeriesCache;
        this.schedule = schedule;
        timetableQuery = timetableQueryProducer.apply(schedule.getCycle().getId());
        costFunctionGenerator = new CachedAllocationDataAggregatorFunction(new AllocationData(workProjectSeriesCache, timetableQuery, bandwidthLimitSource ));
    }


    @Override
    public List<WorkSchemaNodeTaskSource> apply(WorkSchemaNodeAssignment workSchemaNodeAssignment) {
        return workSchemaNodeAssignment.getWorkSchemaNode().resolve(this::createFactory, true);
    }

    private WorkProjectSeriesFactory createFactory(WorkProjectSeriesSchema workProjectSeriesSchema) {
        WorkProjectSeriesFactory workProjectSeriesFactory = new WorkProjectSeriesFactory(workProjectSeriesSchema, workProjectSeriesCache, timetableQuery, schedule);
        workProjectSeriesFactory.setAllocationCostFunctionGenerator(this.costFunctionGenerator);
        return workProjectSeriesFactory;
    }

}

package com.futuredyme.EducationScheduling.Build.Tasks;

import com.futuredyme.EducationScheduling.Build.Boxes.TimetableQueryProducer;
import com.futuredyme.EducationScheduling.Build.Jank.WorkTaskTypeBandwidthLimitSource;
import com.futuredyme.EducationScheduling.Cache.AllocationData;
import com.futuredyme.EducationScheduling.Cache.WorkProjectSeriesCache;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.*;
import com.futuredyme.EducationScheduling.Cache.TimetableQuery;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.Interfaces.AllocationCostFunctionGenerator;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class AssignmentResolverConcrete implements AssignmentResolver {

    private final WorkProjectSeriesCache workProjectSeriesCache;

    private final Schedule schedule;

    private final TimetableQuery timetableQuery;
    private final AllocationCostFunctionGenerator costFunctionGenerator;

    public AssignmentResolverConcrete(@NotNull WorkProjectSeriesCache workProjectSeriesCache, @NotNull Schedule schedule, TimetableQueryProducer timetableQueryProducer, @NotNull WorkTaskTypeBandwidthLimitSource bandwidthLimitSource) {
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

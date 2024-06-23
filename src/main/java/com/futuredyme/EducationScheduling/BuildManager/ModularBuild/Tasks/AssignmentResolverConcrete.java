package com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Tasks;

import com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Boxes.TimetableQueryProducer;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesCache;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.Cycle.WorkSchemaNodeTaskSource;
import com.futuredyme.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;

import java.util.List;

public class AssignmentResolverConcrete implements AssignmentResolver {

    private final WorkProjectSeriesCache workProjectSeriesCache;

    private final Schedule schedule;

    private final TimetableQuery timetableQuery;

    public AssignmentResolverConcrete(WorkProjectSeriesCache workProjectSeriesCache, Schedule schedule, TimetableQueryProducer timetableQueryProducer) {
        this.workProjectSeriesCache = workProjectSeriesCache;
        this.schedule = schedule;
        timetableQuery = timetableQueryProducer.apply(schedule.getCycle().getId());
    }


    @Override
    public List<WorkSchemaNodeTaskSource> apply(WorkSchemaNodeAssignment workSchemaNodeAssignment) {
        return workSchemaNodeAssignment.getWorkSchemaNode().resolve(this::createFactory, true);
    }

    private WorkProjectSeriesFactory createFactory(WorkProjectSeriesSchema workProjectSeriesSchema) {
        return new WorkProjectSeriesFactory(workProjectSeriesSchema, workProjectSeriesCache, timetableQuery, schedule);
    }

}

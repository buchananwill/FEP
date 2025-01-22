package com.futuredyme.Scheduling.TaskSources.Factories;

import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProject;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;

import java.util.Map;
import java.util.function.Function;

public class FactoryToEntityMapper implements Function<WorkProjectSeriesFactory, WorkProject> {
    private final Schedule schedule;

    private final Map<Long, WorkSchema> idToSchemaMap;


    public FactoryToEntityMapper(Schedule schedule, Map<Long, WorkSchema> idToSchemaMap) {
        this.schedule = schedule;


        this.idToSchemaMap = idToSchemaMap;
    }

    @Override
    public WorkProject apply(WorkProjectSeriesFactory workProjectSeriesFactory) {
        WorkSchema workSchema = idToSchemaMap.get(workProjectSeriesFactory.getWorkSchema().getId());


        return new WorkProject(workSchema, schedule);
    }
}

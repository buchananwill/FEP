package com.futuredyme.Scheduling.TaskSources.Factories;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Map;
import java.util.function.Function;

public class FactoryToEntityMapper implements Function<WorkProjectSeriesFactory, WorkProjectSeries> {
    private final Schedule schedule;

    private final Map<Long, WorkSchema> idToSchemaMap;


    public FactoryToEntityMapper(Schedule schedule, Map<Long, WorkSchema> idToSchemaMap) {
        this.schedule = schedule;


        this.idToSchemaMap = idToSchemaMap;
    }

    @Override
    public WorkProjectSeries apply(WorkProjectSeriesFactory workProjectSeriesFactory) {
        WorkSchema workSchema = idToSchemaMap.get(workProjectSeriesFactory.getWorkSchema().getId());


        return new WorkProjectSeries(workSchema, schedule);
    }
}

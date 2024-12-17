package com.futuredyme.Scheduling.TaskSources.Factories;

import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Map;
import java.util.function.Function;

public class FactoryToEntityMapper implements Function<WorkProjectSeriesFactory, WorkProjectSeries> {
    private final Schedule schedule;
    private final @NotNull Map<Long, CycleSubspanGroup> idToCycleSubspanGroupMap;
    private final Map<Long, WorkProjectSeriesSchema> idToSchemaMap;


    public FactoryToEntityMapper(Schedule schedule, Map<Long, WorkProjectSeriesSchema> idToSchemaMap) {
        this.schedule = schedule;
        idToCycleSubspanGroupMap = MappingFunctions.mapIdsToEntities(new HashSet<>(schedule.getCycle().getValidCycleSubspanGroups()));

        this.idToSchemaMap = idToSchemaMap;
    }

    @Override
    public WorkProjectSeries apply(WorkProjectSeriesFactory workProjectSeriesFactory) {
        WorkProjectSeriesSchema workProjectSeriesSchema = idToSchemaMap.get(workProjectSeriesFactory.getWorkProjectSeriesSchema().getId());
        WorkProjectSeries workProjectSeries = new WorkProjectSeries(workProjectSeriesSchema, schedule);

        workProjectSeriesFactory.getAllocationSet()
                .stream()
                .map(CycleSubspanGroupIndexDto::cycleSubspanGroupId)
                .map(idToCycleSubspanGroupMap::get)
                .forEach(workProjectSeries::addWorkTaskSeries);

        return workProjectSeries;
    }
}

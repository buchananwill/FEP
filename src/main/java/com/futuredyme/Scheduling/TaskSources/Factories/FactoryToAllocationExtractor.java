package com.futuredyme.Scheduling.TaskSources.Factories;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.Map;
import java.util.function.BiConsumer;

public class FactoryToAllocationExtractor implements BiConsumer<WorkProjectSeriesFactory, WorkProjectSeries> {
    private final @NotNull Map<Long, CycleSubspanGroup> idToCycleSubspanGroupMap;

    public FactoryToAllocationExtractor(Schedule schedule) {
        idToCycleSubspanGroupMap = MappingFunctions.mapIdsToEntities(new HashSet<>(schedule.getCycle().getValidCycleSubspanGroups()));
    }

    @Override
    public void accept(WorkProjectSeriesFactory workProjectSeriesFactory, WorkProjectSeries workProjectSeries) {
        workProjectSeriesFactory.getAllocationSet()
                .stream()
                .map(CycleSubspanGroupIndexDto::cycleSubspanGroupId)
                .map(idToCycleSubspanGroupMap::get)
                .forEach(workProjectSeries::addWorkTaskSeries);

    }


}

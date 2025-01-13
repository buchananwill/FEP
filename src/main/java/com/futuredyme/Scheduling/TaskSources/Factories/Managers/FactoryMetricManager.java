package com.futuredyme.Scheduling.TaskSources.Factories.Managers;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Metrics.IdToEntitiesMapper;
import com.futuredyme.Entities.Metrics.TaskSourceCycleSubspanGroupMetric;
import com.futuredyme.Entities.Metrics.TaskSourceEntity;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import lombok.Getter;
import lombok.Setter;

import java.util.*;
import java.util.function.BiConsumer;

/**
 * During an automated scheduling during, the {@link FactoryMetricManager} records the results of cost assessments,
 * to later analyse which {@link CycleSubspanGroup} were causing assignment difficulties.
 * */
public class FactoryMetricManager {

    // TODO: Could be Long id to retrieve at the end.
    @Setter
    @Getter
    private UUID workProjectSeriesId;

    // TODO: Replace the two read/write integer maps with arrays indexed by the CSGs BOM index.
    final Map<CycleSubspanGroupIndexDto, Integer> cycleSubspanGroupInfinityCountMap = new HashMap<>();
    final Map<CycleSubspanGroupIndexDto, Integer> cycleSubspanGroupFiniteCountMap = new HashMap<>();

    public FactoryMetricManager() {
        
    }


    /**
     * This method is called in the automated scheduling run, each time a cost assessment is made and returns infinity.
     * */
    public void incrementInfinityCount(CycleSubspanGroupIndexDto cycleSubSpanGroup) {
        cycleSubspanGroupInfinityCountMap.compute(cycleSubSpanGroup, (k, oldValue) -> oldValue == null ? 1 : oldValue + 1);
    }

    /**
     * This method is called in the automated scheduling run, each time a cost assessment is made and returns a finite amount.
     * */
    public void incrementFiniteCount(CycleSubspanGroupIndexDto cycleSubSpanGroup) {
        cycleSubspanGroupFiniteCountMap.compute(cycleSubSpanGroup, (k, oldValue) -> oldValue == null ? 1 : oldValue + 1);
    }

    public void extractCycleSubspanGroupMetrics(TaskSourceEntity taskSourceEntity, IdToEntitiesMapper idToEntitiesMapper) {
        Map<Long, TaskSourceCycleSubspanGroupMetric> csgIdToMetricMap = new HashMap<>();
        extractCounts(taskSourceEntity, idToEntitiesMapper, csgIdToMetricMap, TaskSourceCycleSubspanGroupMetric::setInfinityCostCount, cycleSubspanGroupInfinityCountMap);
        extractCounts(taskSourceEntity, idToEntitiesMapper, csgIdToMetricMap, TaskSourceCycleSubspanGroupMetric::setFiniteCostCount, cycleSubspanGroupFiniteCountMap);
    }

    private void extractCounts(TaskSourceEntity taskSourceEntity, IdToEntitiesMapper idToEntitiesMapper, Map<Long, TaskSourceCycleSubspanGroupMetric> csgIdToMetricMap, BiConsumer<TaskSourceCycleSubspanGroupMetric, Integer> valueConsumer, Map<CycleSubspanGroupIndexDto, Integer> countMap) {
        for (Map.Entry<CycleSubspanGroupIndexDto, Integer> cycleSubspanGroupIndexDtoIntegerEntry : countMap.entrySet()) {
            CycleSubspanGroupIndexDto cycleSubspanGroupIndexDto = cycleSubspanGroupIndexDtoIntegerEntry.getKey();
            Integer infinityCount = cycleSubspanGroupIndexDtoIntegerEntry.getValue();
            Long cycleSubspanGroupId = cycleSubspanGroupIndexDto.cycleSubspanGroupId();
            CycleSubspanGroup cycleSubspanGroup = idToEntitiesMapper.getCycleSubspanGroup(cycleSubspanGroupId);
            TaskSourceCycleSubspanGroupMetric groupMetric = csgIdToMetricMap.computeIfAbsent(cycleSubspanGroupId, k -> taskSourceEntity.addCycleSubspanGroupMetric(cycleSubspanGroup));
            valueConsumer.accept(groupMetric, infinityCount);
        }
    }
}
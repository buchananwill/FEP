package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Metrics.TaskSourceCycleSubspanGroupMetric;

/**
 * DTO for {@link TaskSourceCycleSubspanGroupMetric}
 */
public record WorkProjectSeriesMetricDto(Long id, Integer finiteCostCount, Integer infinityCostCount
) implements DtoWrapper<TaskSourceCycleSubspanGroupMetric, WorkProjectSeriesMetricDto, Long> {

    public static WorkProjectSeriesMetricDto extract(TaskSourceCycleSubspanGroupMetric taskSourceCycleSubspanGroupMetric) {
        return new WorkProjectSeriesMetricDto(
                taskSourceCycleSubspanGroupMetric.getId(),
                taskSourceCycleSubspanGroupMetric.getFiniteCostCount(),
                taskSourceCycleSubspanGroupMetric.getInfinityCostCount()

        );
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "infinityCostCount = " + infinityCostCount + ", " +
                "finiteCostCount = " + finiteCostCount + ")";
    }

    @Override
    public Long getId() {
        return id();
    }

}
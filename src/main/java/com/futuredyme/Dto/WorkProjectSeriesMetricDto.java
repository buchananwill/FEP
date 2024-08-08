package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetric;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO for {@link WorkProjectSeriesMetric}
 */
public record WorkProjectSeriesMetricDto(Long id, Integer finiteCostCount, Integer infinityCostCount
) implements DtoWrapper<WorkProjectSeriesMetric, WorkProjectSeriesMetricDto, Long> {

    public static WorkProjectSeriesMetricDto extract(WorkProjectSeriesMetric workProjectSeriesMetric) {
        return new WorkProjectSeriesMetricDto(
                workProjectSeriesMetric.getId(),
                workProjectSeriesMetric.getFiniteCostCount(),
                workProjectSeriesMetric.getInfinityCostCount()

        );
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "infinityCostCount = " + infinityCostCount + ", " +
                "finiteCostCount = " + finiteCostCount + ")";
    }

    public WorkProjectSeriesMetricDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id();
    }

}
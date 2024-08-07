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

    /**
     * DTO for {@link com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries}
     */
    public record WorkProjectSeriesLeanDto(UUID id,
                                           WorkProjectSeriesMetricDto.WorkProjectSeriesLeanDto.ScheduleLeanDto schedule) implements Serializable {

        @Override
        public String toString() {
            return getClass().getSimpleName() + "(" +
                    "id = " + id + ", " +
                    "schedule = " + schedule + ")";
        }

        /**
         * DTO for {@link com.futuredyme.Entities.Calendar.Schedule}
         */
        public record ScheduleLeanDto(Long id) implements Serializable {

            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (o == null || getClass() != o.getClass()) return false;
                ScheduleLeanDto entity = (ScheduleLeanDto) o;
                return Objects.equals(this.id, entity.id);
            }

            @Override
            public String toString() {
                return getClass().getSimpleName() + "(" +
                        "id = " + id + ")";
            }
        }
    }

    /**
         * DTO for {@link com.futuredyme.Entities.Time.CycleSubspanGroup}
         */
        public record CycleSubspanGroupLeanDto(Integer size, UUID id) {

        @Override
            public String toString() {
                return getClass().getSimpleName() + "(" +
                        "size = " + size + ", " +
                        "id = " + id + ")";
            }
        }

    /**
         * DTO for {@link BuildMetric}
         */
        public record BuildMetricLeanDto(UUID id) {

        @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (o == null || getClass() != o.getClass()) return false;
                BuildMetricLeanDto entity = (BuildMetricLeanDto) o;
                return Objects.equals(this.id, entity.id);
            }

        @Override
            public String toString() {
                return getClass().getSimpleName() + "(" +
                        "id = " + id + ")";
            }
        }
}
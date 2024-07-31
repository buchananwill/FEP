package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Metrics.BuildMetric;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO for {@link com.futuredyme.Entities.Metrics.BuildMetric}
 */
@GenerateZodSchema
public class BuildMetricDto implements Serializable, DtoWrapper<BuildMetric, BuildMetricDto, UUID> {
    private final UUID id;
    private final String finalState;
    private final Integer totalAllocationLoops;
    private final Long scheduleId;
    private final List<QueueTreeNodeDto> queueTreeNodes;

    public BuildMetricDto(UUID id, String finalState, Integer totalAllocationLoops, Long scheduleId, List<QueueTreeNodeDto> queueTreeNodes) {
        this.id = id;
        this.finalState = finalState;
        this.totalAllocationLoops = totalAllocationLoops;
        this.scheduleId = scheduleId;
        this.queueTreeNodes = queueTreeNodes;
    }

    public List<QueueTreeNodeDto> getQueueTreeNodes() {
        return queueTreeNodes;
    }

    public UUID getId() {
        return id;
    }

    public String getFinalState() {
        return finalState;
    }

    public Integer getTotalAllocationLoops() {
        return totalAllocationLoops;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, finalState, totalAllocationLoops);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BuildMetricDto entity = (BuildMetricDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.finalState, entity.finalState) &&
                Objects.equals(this.totalAllocationLoops, entity.totalAllocationLoops);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "getId = " + id + ", " +
                "finalState = " + finalState + ", " +
                "totalAllocationLoops = " + totalAllocationLoops + ")";
    }

    public Long getScheduleId() {
        return scheduleId;
    }

    @Override
    public BuildMetricDto unWrapDto() {
        return this;
    }
}
package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Metrics.BuildMetric;


import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link com.futuredyme.Entities.Metrics.BuildMetric}
 */

public class BuildMetricDto implements Serializable, DtoWrapper<BuildMetric, BuildMetricDto, Long> {
    private final Long id;
    private final String finalState;
    private final Integer totalNodeSteps;
    private final Long scheduleId;
    private final List<QueueTreeNodeDto> queueTreeNodes;

    public BuildMetricDto(Long id, String finalState, Integer totalNodeSteps, Long scheduleId, List<QueueTreeNodeDto> queueTreeNodes) {
        this.id = id;
        this.finalState = finalState;
        this.totalNodeSteps = totalNodeSteps;
        this.scheduleId = scheduleId;
        this.queueTreeNodes = queueTreeNodes;
    }

    public List<QueueTreeNodeDto> getQueueTreeNodes() {
        return queueTreeNodes;
    }

    public Long getId() {
        return id;
    }

    public String getFinalState() {
        return finalState;
    }

    public Integer getTotalNodeSteps() {
        return totalNodeSteps;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, finalState, totalNodeSteps);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BuildMetricDto entity = (BuildMetricDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.finalState, entity.finalState) &&
                Objects.equals(this.totalNodeSteps, entity.totalNodeSteps);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "getId = " + id + ", " +
                "finalState = " + finalState + ", " +
                "totalAllocationLoops = " + totalNodeSteps + ")";
    }

    public Long getScheduleId() {
        return scheduleId;
    }

}
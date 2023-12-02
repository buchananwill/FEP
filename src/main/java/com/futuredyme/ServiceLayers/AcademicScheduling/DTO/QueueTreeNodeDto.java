package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.QueueTreeNode}
 */
public class QueueTreeNodeDto implements Serializable {
    private final String id;

    private final Integer nodeNumber;

    private final Integer taskSize;
    private final Integer degreeOfNesting;
    private final Integer netFailureCount;
    private final Integer batchSize;
    private final Integer totalAllocationArea;
    private final Integer yearGroup;
    private final List<StringIntegerTuple> subjectContactTimeUnits;

    public QueueTreeNodeDto(String id, Integer nodeNumber, Integer taskSize, Integer degreeOfNesting, Integer netFailureCount, Integer batchSize, Integer totalAllocationArea, Integer yearGroup, List<StringIntegerTuple> subjectContactTimeUnits) {
        this.id = id;
        this.nodeNumber = nodeNumber;
        this.taskSize = taskSize;
        this.degreeOfNesting = degreeOfNesting;
        this.netFailureCount = netFailureCount;
        this.batchSize = batchSize;
        this.totalAllocationArea = totalAllocationArea;
        this.yearGroup = yearGroup;
        this.subjectContactTimeUnits = subjectContactTimeUnits;
    }

    public Integer getBatchSize() {
        return batchSize;
    }

    public Integer getTotalAllocationArea() {
        return totalAllocationArea;
    }

    public Integer getYearGroup() {
        return yearGroup;
    }

    public List<StringIntegerTuple> getSubjectContactTimeUnits() {
        return subjectContactTimeUnits;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, taskSize, degreeOfNesting, netFailureCount);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QueueTreeNodeDto entity = (QueueTreeNodeDto) o;
        return Objects.equals(this.id, entity.getId()) &&
                Objects.equals(this.taskSize, entity.getTaskSize()) &&
                Objects.equals(this.degreeOfNesting, entity.getDegreeOfNesting()) &&
                Objects.equals(this.netFailureCount, entity.getNetFailureCount());
    }

    public String getId() {
        return id;
    }

    public Integer getTaskSize() {
        return taskSize;
    }

    public Integer getDegreeOfNesting() {
        return degreeOfNesting;
    }

    public Integer getNetFailureCount() {
        return netFailureCount;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "taskSize = " + taskSize + ", " +
                "degreeOfNesting = " + degreeOfNesting + ", " +
                "netFailureCount = " + netFailureCount + ")";
    }

    public Integer getNodeNumber() {
        return nodeNumber;
    }
}
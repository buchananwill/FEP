package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.WorkProjectSeriesNodeLinkDto;
import com.futuredyme.Entities.Metrics.QueueTreeNode;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesNodeLink;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.*;

/**
 * DTO for {@link QueueTreeNode}
 */
@GenerateZodSchema
public record QueueTreeNodeDto(
        String id,
        Integer nodeNumber,
        Integer taskSize,
        Integer degreeOfNesting,
        Integer netFailureCount,
        Integer batchSize,
        Integer totalAllocationArea,
        List<WorkProjectSeriesNodeLinkDto> workProjectSeriesNodeLinks) implements Serializable {

    private static @NotNull QueueTreeNodeDto getQueueTreeNodeDto(QueueTreeNode queueTreeNode, List<WorkProjectSeriesNodeLink> workProjectSeriesNodeLinks) {
        UUID id = queueTreeNode.getId();
        Integer nodeNumber = queueTreeNode.getNodeNumber();
        Integer degreeOfNesting = queueTreeNode.getDegreeOfNesting();
        Integer taskSize = queueTreeNode.getTaskSize();
        int batchSize = workProjectSeriesNodeLinks.size();
        int totalAllocationArea = taskSize * batchSize;
        Integer failureCount = Optional.ofNullable(queueTreeNode.getFailureCount()).orElse(0);
        Integer successCount = Optional.ofNullable(queueTreeNode.getSuccessCount()).orElse(0);
        int netFailureCount = failureCount - successCount + 1;

        return new QueueTreeNodeDto(
                id.toString(),
                nodeNumber,
                taskSize,
                degreeOfNesting,
                netFailureCount,
                batchSize,
                totalAllocationArea,
                workProjectSeriesNodeLinks.stream().map(WorkProjectSeriesNodeLink::convertToDto).toList()
        );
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
        return Objects.equals(this.id, entity.id()) &&
                Objects.equals(this.taskSize, entity.taskSize()) &&
                Objects.equals(this.degreeOfNesting, entity.degreeOfNesting()) &&
                Objects.equals(this.netFailureCount, entity.netFailureCount());
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "getId = " + id + ", " +
                "taskSize = " + taskSize + ", " +
                "degreeOfNesting = " + degreeOfNesting + ", " +
                "netFailureCount = " + netFailureCount + ")";
    }

    public static QueueTreeNodeDto extract(QueueTreeNode queueTreeNode) {
        Set<WorkProjectSeriesNodeLink> workProjectSeriesNodeLinks = queueTreeNode.getWorkProjectSeriesNodeLinks();
        return QueueTreeNodeDto.getQueueTreeNodeDto(queueTreeNode, new ArrayList<>(workProjectSeriesNodeLinks));
    }
}
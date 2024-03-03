package com.futuredyme.ServiceLayers.Dto.Academic;

import com.futuredyme.Data.Domain.EducationScheduling.Cycle.KnowledgeDomainBandwidthToken;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.QueueTreeNode;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics.WorkProjectSeriesNodeLink;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.Dto.Generic.StringIntegerTuple;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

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

        Integer yearGroup,

        List<StringIntegerTuple> subjectContactTimeUnits
) implements Serializable {

    public static QueueTreeNodeDto extractQtreeNodeDto(Map.Entry<QueueTreeNode, List<WorkProjectSeriesNodeLink>> queueTreeNodeMapListEntry) {
        QueueTreeNode queueTreeNode = queueTreeNodeMapListEntry.getKey();
        List<WorkProjectSeriesNodeLink> cycleNodeLinks = queueTreeNodeMapListEntry.getValue();
        UUID id = queueTreeNode.getId();
        Integer nodeNumber = queueTreeNode.getNodeNumber();
        Integer degreeOfNesting = queueTreeNode.getDegreeOfNesting();
        Integer taskSize = queueTreeNode.getTaskSize();
        int batchSize = cycleNodeLinks.size();
        int totalAllocationArea = taskSize * batchSize;
        Integer failureCount = Optional.ofNullable(queueTreeNode.getFailureCount()).orElse(0);
        Integer successCount = Optional.ofNullable(queueTreeNode.getSuccessCount()).orElse(0);
        int netFailureCount = failureCount - successCount + 1;
        Integer yearGroup = cycleNodeLinks.stream()
                .map(WorkProjectSeriesNodeLink::getServiceProductCycle)
                .map(WorkProjectSeries::getServiceProductCycleSchema)
                .map(WorkProjectSeriesSchema::getKnowledgeLevel)
                .map(KnowledgeLevel::getLevelOrdinal)
                .findFirst().orElse(-1);

        Map<KnowledgeDomain, List<WorkProjectSeriesNodeLink>> collect = cycleNodeLinks
                .stream()
                .collect(Collectors.groupingBy(serviceProductSeriesNodeLink ->
                        serviceProductSeriesNodeLink
                                .getServiceProductCycle()
                                .getServiceProductCycleSchema()
                                .getWorkTaskType()
                                .getKnowledgeDomain()
                ));
        List<StringIntegerTuple> knowledgeDomainNameBandwidthMap = collect.entrySet().stream().map(knowledgeDomainListEntry ->
                new StringIntegerTuple(
                        knowledgeDomainListEntry.getKey().getName(),
                        knowledgeDomainListEntry.getValue().stream().map(WorkProjectSeriesNodeLink::getServiceProductCycle)
                                .map(WorkProjectSeries::getKnowledgeDomainBandwidthToken)
                                .distinct()
                                .mapToInt(KnowledgeDomainBandwidthToken::getValue)
                                .map(integer -> integer * taskSize).sum()
                )
        ).toList();

        return new QueueTreeNodeDto(
                id.toString(),
                nodeNumber,
                taskSize,
                degreeOfNesting,
                netFailureCount,
                batchSize,
                totalAllocationArea,
                yearGroup,
                knowledgeDomainNameBandwidthMap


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
}
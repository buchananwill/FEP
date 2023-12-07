package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.KnowledgeDomainBandwidthToken;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.QueueTreeNode;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.ServiceProductCycleNodeLink;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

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

    public static QueueTreeNodeDto extractQtreeNodeDto(Map.Entry<QueueTreeNode, List<ServiceProductCycleNodeLink>> queueTreeNodeMapListEntry) {
        QueueTreeNode queueTreeNode = queueTreeNodeMapListEntry.getKey();
        List<ServiceProductCycleNodeLink> cycleNodeLinks = queueTreeNodeMapListEntry.getValue();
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
                .map(ServiceProductCycleNodeLink::getServiceProductCycle)
                .map(ServiceProductCycle::getServiceProductCycleSchema)
                .map(ServiceProductCycleSchema::getKnowledgeLevel)
                .map(KnowledgeLevel::getLevelOrdinal)
                .findFirst().orElse(-1);

        Map<KnowledgeDomain, List<ServiceProductCycleNodeLink>> collect = cycleNodeLinks
                .stream()
                .collect(Collectors.groupingBy(serviceProductCycleNodeLink ->
                        serviceProductCycleNodeLink
                                .getServiceProductCycle()
                                .getServiceProductCycleSchema()
                                .getServiceProductType()
                                .getKnowledgeDomain()
                ));
        List<StringIntegerTuple> knowledgeDomainNameBandwidthMap = collect.entrySet().stream().map(knowledgeDomainListEntry ->
                new StringIntegerTuple(
                        knowledgeDomainListEntry.getKey().getName(),
                        knowledgeDomainListEntry.getValue().stream().map(ServiceProductCycleNodeLink::getServiceProductCycle)
                                .map(ServiceProductCycle::getKnowledgeDomainBandwidthToken)
                                .distinct()
                                .mapToInt(KnowledgeDomainBandwidthToken::getValue)
                                .map(integer -> integer*taskSize).sum()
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
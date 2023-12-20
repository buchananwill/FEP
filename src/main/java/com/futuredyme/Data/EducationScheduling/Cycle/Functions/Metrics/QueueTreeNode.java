package com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorkerGrouping;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.HungarianAuction.Method.Assignment;
import com.futuredyme.Data.HungarianAuction.TaskElements.*;
import com.futuredyme.Data.HungarianAuction.WorkerElements.DomainProxy;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;

import java.util.*;
import java.util.stream.Collectors;

@NamedEntityGraph(
        name = QueueTreeNode.QUEUE_TREE_NODE_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "nodeNumber"),
                @NamedAttributeNode(value = "taskSize"),
                @NamedAttributeNode(value = "degreeOfNesting"),
                @NamedAttributeNode(value = "successCount"),
                @NamedAttributeNode(value = "failureCount"),
                @NamedAttributeNode(value = "buildMetric", subgraph = "buildMetric.subgraph"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "buildMetric.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                )
        }
)
@Entity
@Table(name = AcademicConstants.QUEUETREENODE_TABLE_NAME, uniqueConstraints = {
        @UniqueConstraint(name = "uc_queuetreenode_node_number", columnNames = {"node_number", "build_metric_id"})
})
public class QueueTreeNode {
    public static final String QUEUE_TREE_NODE_GRAPH = "QueueTreeNode.graph";
    @Id
    @Column(name = AcademicConstants.QUEUETREENODE_COLUMN_ID_NAME, nullable = false)
    private UUID id;

    @Column(name = AcademicConstants.QUEUETREEMETRIC_COLUMN_NODENUMBER_NAME, nullable = false)
    private Integer nodeNumber;

    @Column(name = AcademicConstants.QUEUETREENODE_COLUMN_TASKSIZE_NAME, nullable = false)
    private Integer taskSize;

    @Column(name = AcademicConstants.QUEUETREENODE_COLUMN_DEGREEOFNESTING_NAME, nullable = false)
    private Integer degreeOfNesting;

    @Column(name = AcademicConstants.QUEUETREENODE_COLUMN_SUCCESSCOUNT_NAME)
    private Integer successCount;

    @Column(name = AcademicConstants.QUEUETREENODE_COLUMN_FAILURECOUNT_NAME)
    private Integer failureCount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "build_metric_id", nullable = false)
    private BuildMetric buildMetric;
    @OneToMany(mappedBy = "queueTreeNode", cascade = {CascadeType.ALL})
    private Set<ServiceProductCycleNodeLink> serviceProductCycleNodeLinks = new HashSet<>();

    public QueueTreeNode() {
    }



    public QueueTreeNode(TaskBatch<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryTaskBatch, Integer nodeNumber, Integer successCount, Integer failureCount, BuildMetric buildMetric) {
        this.id = UUID.randomUUID();
        this.nodeNumber = nodeNumber;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.buildMetric = buildMetric;
        this.buildMetric.getQueueTreeNodes().add(this);
        this.taskSize = cycleFactoryTaskBatch.getTaskSize();
        this.degreeOfNesting = cycleFactoryTaskBatch.getDegreeOfNesting();
        generateNodeLinks(cycleFactoryTaskBatch);
    }

    private void generateNodeLinks(TaskBatch<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryTaskBatch) {
        Map<TaskSource<CycleFactory, CycleFactoryWorkerGrouping>, WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping>> collect = cycleFactoryTaskBatch.getOutcomes().stream().collect(Collectors.toMap(
                assignment -> assignment.task().getTaskSource(),
                Assignment::workerGrouping
        ));
        cycleFactoryTaskBatch.getTasks()
                .stream()
                .map(taskRequest -> {
                    return extractNodeLinkLists(taskRequest, collect);
                })
                .flatMap(List::stream)
                .distinct()
                .map(serviceProductCycleNodeLinkFromStream -> serviceProductCycleNodeLinkFromStream.setQueueTreeNode(this))
                .forEach(serviceProductCycleNodeLinks::add);
    }

    private static List<ServiceProductCycleNodeLink> extractNodeLinkLists(TaskRequest<CycleFactory, CycleFactoryWorkerGrouping> taskRequest, Map<TaskSource<CycleFactory, CycleFactoryWorkerGrouping>, WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping>> collect) {
        if (collect.isEmpty()) return new ArrayList<>();
        TaskSource<CycleFactory, CycleFactoryWorkerGrouping> taskSource = taskRequest.getTaskSource();
        WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryWorkerGrouping = collect.get(taskSource);
        List<CycleFactory> nodeLinks = taskSource.getNodeLinks();
        CycleSubspanGroup cycleSubspanGroup = null;
        if (cycleFactoryWorkerGrouping instanceof CycleFactoryWorkerGrouping factoryWorkerGrouping) {
            cycleSubspanGroup = factoryWorkerGrouping.getCycleSubspanGroup();
        } else if (cycleFactoryWorkerGrouping instanceof DomainProxy<CycleFactory, CycleFactoryWorkerGrouping> domainProxy) {
            WorkerGrouping<CycleFactory, CycleFactoryWorkerGrouping> optimalWorkerGrouping = domainProxy.getOptimalWorkerGrouping(taskRequest);
            if (optimalWorkerGrouping instanceof CycleFactoryWorkerGrouping factoryWorkerGrouping)
                cycleSubspanGroup = factoryWorkerGrouping.getCycleSubspanGroup();
        } else throw new IllegalArgumentException("Incorrect type of Worker Grouping Supplied");
        if (cycleSubspanGroup == null) throw new IllegalStateException("Unable to case Worker Grouping to appropriate type");
        List<ServiceProductCycleNodeLink> list = new ArrayList<>();
        for (CycleFactory cycleFactory : nodeLinks) {
            List<ServiceProductCycleNodeLink> productCycleNodeLinks = cycleFactory.getServiceProductCycleNodeLinks(cycleSubspanGroup);
            list.addAll(productCycleNodeLinks);
        }
        return list;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof QueueTreeNode that)) return false;
        return id.equals(that.getId());
    }

    public UUID getId() {
        return id;
    }

    protected QueueTreeNode setId(UUID id) {
        this.id = id;
        return this;
    }

    public Integer getDegreeOfNesting() {
        return degreeOfNesting;
    }

    public QueueTreeNode setDegreeOfNesting(Integer degreeOfNesting) {
        this.degreeOfNesting = degreeOfNesting;
        return this;
    }

    public Integer getTaskSize() {
        return taskSize;
    }

    public QueueTreeNode setTaskSize(Integer taskSize) {
        this.taskSize = taskSize;
        return this;
    }

    public Integer getNodeNumber() {
        return nodeNumber;
    }

    public QueueTreeNode setNodeNumber(Integer nodeNumber) {
        this.nodeNumber = nodeNumber;
        return this;
    }

    public BuildMetric getBuildMetric() {
        return buildMetric;
    }

    public QueueTreeNode setBuildMetric(BuildMetric buildMetric) {
        this.buildMetric = buildMetric;
        return this;
    }

    public Integer getFailureCount() {
        return failureCount;
    }

    public QueueTreeNode setFailureCount(Integer failureCount) {
        this.failureCount = failureCount;
        return this;
    }

    public Integer getSuccessCount() {
        return successCount;
    }

    public QueueTreeNode setSuccessCount(Integer successCount) {
        this.successCount = successCount;
        return this;
    }

    public Set<ServiceProductCycleNodeLink> getServiceProductCycleNodeLinks() {
        return serviceProductCycleNodeLinks;
    }

    protected void setServiceProductCycleNodeLinks(Set<ServiceProductCycleNodeLink> serviceProductCycleNodeLinks) {
        this.serviceProductCycleNodeLinks = serviceProductCycleNodeLinks;
    }

    @PrePersist
    public void prePersist() {
        for (ServiceProductCycleNodeLink serviceProductCycleNodeLink : getServiceProductCycleNodeLinks()) {
            ServiceProductCycle serviceProductCycle = serviceProductCycleNodeLink.getServiceProductCycle();
            if (serviceProductCycle.getSchedule() == null) {
                serviceProductCycle.setSchedule(this.getBuildMetric().getSchedule());
            }
        }
    }
}

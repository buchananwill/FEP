package com.futuredyme.Entities.Metrics;

import com.futuredyme.Dto.Generic.Secondary.QueueTreeNodeDto;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Algorithms.HungarianAuction.Method.Assignment;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.*;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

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
        @UniqueConstraint(name = "uc_queue_tree_node_node_number", columnNames = {"node_number", "build_metric_id"})
})
public class QueueTreeNode {
    public static final String QUEUE_TREE_NODE_GRAPH = "QueueTreeNode.graph";
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "node_number", nullable = false)
    private Integer nodeNumber;

    @Column(name = "task_size", nullable = false)
    private Integer taskSize;

    @Column(name = "degree_of_nesting", nullable = false)
    private Integer degreeOfNesting;

    @Column(name = "success_count")
    private Integer successCount;

    @Column(name = "failure_count")
    private Integer failureCount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "build_metric_id", nullable = false)
    private BuildMetric buildMetric;

    @OneToMany(mappedBy = "queueTreeNode", cascade = {CascadeType.ALL})
    @Fetch(FetchMode.SUBSELECT)
    private Set<WorkProjectSeriesNodeLink> workProjectSeriesNodeLinks = new HashSet<>();

    public QueueTreeNode() {
    }



    public QueueTreeNode(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryTaskBatch, Integer nodeNumber, Integer successCount, Integer failureCount, BuildMetric buildMetric) {
        this.id = UUID.randomUUID();
        this.nodeNumber = nodeNumber;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.buildMetric = buildMetric;
        this.buildMetric.getQueueTreeNodes().add(this);
        this.taskSize = cycleFactoryTaskBatch.getTaskSize();
        this.degreeOfNesting = cycleFactoryTaskBatch.getDegreeOfNesting();

    }

    public void generateNodeLinks(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryTaskBatch) {
        Map<TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>, WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping>> collect = cycleFactoryTaskBatch.getOutcomes().stream().collect(Collectors.toMap(
                assignment -> assignment.task().getTaskSource(),
                Assignment::workerGrouping
        ));
        cycleFactoryTaskBatch.getTasks()
                .forEach(taskRequest -> extractNodeLinkLists(taskRequest, collect));

    }

    private void extractNodeLinkLists(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest, Map<TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>, WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping>> collect) {
        if (collect.isEmpty()) return;
        TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> taskSource = taskRequest.getTaskSource();
        WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryWorkerGrouping = collect.get(taskSource);
        List<WorkProjectSeriesFactory> nodeLinks = taskSource.getNodeLinks();

        CycleSubspanGroup cycleSubspanGroup =  cycleFactoryWorkerGrouping.unboxWorkerGrouping(taskRequest).getCycleSubspanGroup();

        for (WorkProjectSeriesFactory workProjectSeriesFactory : nodeLinks) {
            workProjectSeriesFactory.establishQueueTreeNodeLink(cycleSubspanGroup, this);
        }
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

    public Set<WorkProjectSeriesNodeLink> getWorkProjectSeriesNodeLinks() {
        return workProjectSeriesNodeLinks;
    }


    public QueueTreeNodeDto convertToDto() {
        return QueueTreeNodeDto.extract(this);
    }
}

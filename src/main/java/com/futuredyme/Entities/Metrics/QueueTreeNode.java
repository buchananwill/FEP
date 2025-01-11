package com.futuredyme.Entities.Metrics;

import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.Generic.Secondary.QueueTreeNodeDto;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Algorithms.HungarianAuction.Method.Assignment;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.*;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.*;
import java.util.stream.Collectors;

@NamedEntityGraph(
        name = QueueTreeNode.QUEUE_TREE_NODE_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "nodeNumber"),
                @NamedAttributeNode(value = "taskSize"),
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
@Getter
@Setter
public class QueueTreeNode {
    public static final String QUEUE_TREE_NODE_GRAPH = "QueueTreeNode.graph";
    @Id
    @Column(name = "id", nullable = false)
    @GeneratedValue
    private Long id;

    @Column(name = "node_number", nullable = false)
    private Integer nodeNumber;

    @Column(name = "task_size", nullable = false)
    private Integer taskSize;

    @Column(name = "success_count")
    private Integer successCount;

    @Column(name = "failure_count")
    private Integer failureCount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "build_metric_id", nullable = false)
    private BuildMetric buildMetric;

    @OneToMany(mappedBy = "queueTreeNode", cascade = {CascadeType.ALL})
    private Set<QueueTreeNodeTask> queueTreeNodeTasks = new HashSet<>();

    /**
     * For HIBERNATE
     * */
    protected QueueTreeNode() {
    }



    protected QueueTreeNode(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryTaskBatch, Integer nodeNumber, Integer successCount, Integer failureCount, BuildMetric buildMetric) {
        this.nodeNumber = nodeNumber;
        this.successCount = successCount;
        this.failureCount = failureCount;
        this.buildMetric = buildMetric;
        this.taskSize = cycleFactoryTaskBatch.getTaskSize();

    }

    protected QueueTreeNode(Integer nodeNumber, BuildMetric buildMetric, SuccessFailureExtractor successFailureExtractor) {
        setBuildMetric(buildMetric);
        setNodeNumber(nodeNumber);
        setSuccessCount(successFailureExtractor.getSuccessCount(nodeNumber));
        setFailureCount(successFailureExtractor.getFailureCount(nodeNumber));
    }

    public void addTasks(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleFactoryTaskBatch) {
        Map<TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>, WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping>> collect = cycleFactoryTaskBatch.getOutcomes().stream().collect(Collectors.toMap(
                assignment -> assignment.task().getTaskSource(),
                Assignment::workerGrouping
        ));
        cycleFactoryTaskBatch.getTasks()
                .forEach(taskRequest -> extractNodeLinkLists(taskRequest, collect));

    }

    private void extractNodeLinkLists(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest, Map<TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>, WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping>> collect) {

        TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> taskSource = taskRequest.getTaskSource();
        CycleSubspanGroup cycleSubspanGroupOrNull = Optional.ofNullable(collect.get(taskSource)).map(wGrouping -> wGrouping.unboxWorkerGrouping(taskRequest)).map(CycleWorkerGrouping::getCycleSubspanGroupIndexDto).map(this::findCycleSubspanGroup).orElse(null);

        List<WorkProjectSeriesFactory> nodeLinks = taskSource.getNodeLinks();

        for (WorkProjectSeriesFactory workProjectSeriesFactory : nodeLinks) {
            workProjectSeriesFactory.establishQueueTreeNodeLink(cycleSubspanGroupOrNull, this);
        }
    }

    private CycleSubspanGroup findCycleSubspanGroup(CycleSubspanGroupIndexDto cycleSubspanGroupIndexDto) {
        return buildMetric.getSchedule().getCycle().getValidCycleSubspanGroups().stream().filter(csg -> csg.getId().equals(cycleSubspanGroupIndexDto.cycleSubspanGroupId())).findFirst().orElse(null);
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


    public QueueTreeNodeDto convertToDto() {
        return QueueTreeNodeDto.extract(this);
    }
}

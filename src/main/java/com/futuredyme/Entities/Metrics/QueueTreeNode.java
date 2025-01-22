package com.futuredyme.Entities.Metrics;

import com.futuredyme.Dto.Generic.Secondary.QueueTreeNodeDto;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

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
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "queue_tree_node_id_gen")
    @SequenceGenerator(name = "queue_tree_node_id_gen", sequenceName = "queue_tree_node_id_seq", allocationSize = 1)
    private Long id;

    @Column(name = "node_number", nullable = false)
    private Integer nodeNumber;

    @Column(name = "success_count")
    private Integer successCount;

    @Column(name = "failure_count")
    private Integer failureCount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "build_metric_id", nullable = false)
    private BuildMetric buildMetric;

    @OneToMany(mappedBy = "queueTreeNode", cascade = {CascadeType.ALL}, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    private Set<QueueTreeNodeTask> queueTreeNodeTasks = new HashSet<>();

    @NotNull
    @Column(name = "task_size", nullable = false)
    private Integer taskSize;

    /**
     * For HIBERNATE
     * */
    protected QueueTreeNode() {
    }

    protected QueueTreeNode(Integer nodeNumber, BuildMetric buildMetric, SuccessFailureExtractor successFailureExtractor) {
        setBuildMetric(buildMetric);
        setNodeNumber(nodeNumber);
        setSuccessCount(successFailureExtractor.getSuccessCount(nodeNumber));
        setFailureCount(successFailureExtractor.getFailureCount(nodeNumber));
    }

    public QueueTreeNodeTask addTask(TaskSourceEntity taskSourceEntity) {
        QueueTreeNodeTask queueTreeNodeTask = new QueueTreeNodeTask(this, taskSourceEntity);
        queueTreeNodeTasks.add(queueTreeNodeTask);
        return queueTreeNodeTask;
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

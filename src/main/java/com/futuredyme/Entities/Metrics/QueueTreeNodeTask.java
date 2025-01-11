package com.futuredyme.Entities.Metrics;

import com.futuredyme.Dto.WorkProjectSeriesNodeLinkDto;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.Optional;

@Entity
@Table(name = AcademicConstants.SERVICEPRODUCTCYCLENODELINK_TABLE_NAME, uniqueConstraints = {
        @UniqueConstraint(name = "uc_work_project_series_node_link", columnNames = {"queue_tree_node_id", "work_project_series_id", "outcome_id"})
})
@Audited
public class QueueTreeNodeTask {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "queue_tree_node_id")
    @NotAudited
    private QueueTreeNode queueTreeNode;

    @ManyToOne
    @JoinColumn(name = "task_source_id")
    private TaskSource taskSource;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "outcome_id")
    @Nullable
    private CycleSubspanGroup outcome = null;

    public TaskSource getTaskSource() {
        return taskSource;
    }

    public void setTaskSource(TaskSource taskSource) {
        this.taskSource = taskSource;
    }

    protected QueueTreeNodeTask() {

    }

    @Nullable
    public CycleSubspanGroup getOutcome() {
        return outcome;
    }

    public QueueTreeNodeTask setOutcome(CycleSubspanGroup outcome) {
        this.outcome = outcome;
        return this;
    }


    public QueueTreeNode getQueueTreeNode() {
        return queueTreeNode;
    }

    protected QueueTreeNodeTask setQueueTreeNode(QueueTreeNode queueTreeNode) {
        this.queueTreeNode = queueTreeNode;
        return this;
    }

    public Long getId() {
        return id;
    }

    protected QueueTreeNodeTask setId(Long id) {
        this.id = id;
        return this;
    }

    public WorkProjectSeriesNodeLinkDto convertToDto() {
        return new WorkProjectSeriesNodeLinkDto(
                getId(),
                getWorkProjectSeries().getId(),
                Optional.ofNullable(getOutcome()).map(Identifiable::getId).orElse(null)
        );
    }
}

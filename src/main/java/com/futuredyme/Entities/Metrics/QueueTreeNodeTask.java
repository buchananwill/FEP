package com.futuredyme.Entities.Metrics;

import com.futuredyme.Dto.QueueTreeNodeTaskDto;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Table(name = AcademicConstants.SERVICEPRODUCTCYCLENODELINK_TABLE_NAME, uniqueConstraints = {
        @UniqueConstraint(name = "uc_work_project_series_node_link", columnNames = {"queue_tree_node_id", "work_project_series_id", "outcome_id"})
})
@Audited
@Getter
@Setter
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
    private TaskSourceEntity taskSourceEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "outcome_id")
    @Nullable
    private CycleSubspanGroup outcome = null;

    /**
     * HIBERNATE
     * */
    protected QueueTreeNodeTask() {
    }

    public QueueTreeNodeTask(QueueTreeNode queueTreeNode, TaskSourceEntity taskSourceEntity) {
        this.queueTreeNode = queueTreeNode;
        this.taskSourceEntity = taskSourceEntity;
    }

    public QueueTreeNodeTaskDto convertToDto() {
        throw new IllegalStateException("Not Implemented");
    }
}

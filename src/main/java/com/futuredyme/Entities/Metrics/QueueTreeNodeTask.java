package com.futuredyme.Entities.Metrics;

import com.futuredyme.Dto.QueueTreeNodeTaskDto;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Table(name = "queue_tree_node_task", uniqueConstraints = {
        @UniqueConstraint(name = "qtnt_q_tree_t_source_unique", columnNames = {"queue_tree_node_id", "task_source_entity_id"}),
        @UniqueConstraint(name = "qtnt_csg_t_source_unique", columnNames = {"task_source_entity_id", "cycle_subspan_group_id"})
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
    @JoinColumn(name = "task_source_entity_id")
    private TaskSourceEntity taskSourceEntity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_group_id")
    @Nullable
    private CycleSubspanGroup cycleSubspanGroup = null;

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

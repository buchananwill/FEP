package com.futuredyme.Entities.Metrics;

import com.futuredyme.Dto.WorkProjectSeriesNodeLinkDto;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.Objects;
import java.util.Optional;

@Entity
@Table(name = AcademicConstants.SERVICEPRODUCTCYCLENODELINK_TABLE_NAME, uniqueConstraints = {
        @UniqueConstraint(name = "uc_work_project_series_node_link", columnNames = {"queue_tree_node_id", "work_project_series_id", "outcome_id"})
})
@Audited
public class WorkProjectSeriesNodeLink {
    public static final String SERVICE_PRODUCT_CYCLE_NODE_LINK_GRAPH = "ServiceProductCycleNodeLink.graph";
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "queue_tree_node_id")
    @NotAudited
    private QueueTreeNode queueTreeNode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_project_series_id", nullable = false)
    private WorkProjectSeries workProjectSeries;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "outcome_id")
    @Nullable
    private CycleSubspanGroup outcome;

    @Column(name = "work_project_series_to_string")
    private String workProjectSeriesToString;

    public WorkProjectSeriesNodeLink(WorkProjectSeries workProjectSeries, @Nullable CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode) {
        this.workProjectSeries = workProjectSeries;
        this.queueTreeNode = queueTreeNode;
        this.outcome = cycleSubspanGroup;
        this.workProjectSeriesToString = workProjectSeries.toString();
        queueTreeNode.getWorkProjectSeriesNodeLinks().add(this);
    }

    protected WorkProjectSeriesNodeLink() {
    }

    public String getWorkProjectSeriesToString() {
        return workProjectSeriesToString;
    }

    public WorkProjectSeriesNodeLink setWorkProjectSeriesToString(String serviceProductSeriesToString) {
        this.workProjectSeriesToString = serviceProductSeriesToString;
        return this;
    }

    @Nullable
    public CycleSubspanGroup getOutcome() {
        return outcome;
    }

    public WorkProjectSeriesNodeLink setOutcome(CycleSubspanGroup outcome) {
        this.outcome = outcome;
        return this;
    }

    @Override
    public int hashCode() {
        return Objects.hash(queueTreeNode, workProjectSeries);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkProjectSeriesNodeLink that)) return false;
        return Objects.equals(queueTreeNode, that.getQueueTreeNode()) && Objects.equals(workProjectSeries, that.getWorkProjectSeries());
    }

    public QueueTreeNode getQueueTreeNode() {
        return queueTreeNode;
    }

    public WorkProjectSeries getWorkProjectSeries() {
        return workProjectSeries;
    }

    protected WorkProjectSeriesNodeLink setQueueTreeNode(QueueTreeNode queueTreeNode) {
        this.queueTreeNode = queueTreeNode;
        return this;
    }

    protected WorkProjectSeriesNodeLink setWorkProjectSeries(WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
        return this;
    }

    public Long getId() {
        return id;
    }

    protected WorkProjectSeriesNodeLink setId(Long id) {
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

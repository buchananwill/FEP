package com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics;

import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.Objects;
//
//@NamedEntityGraph(
//        name = WorkProjectSeriesNodeLink.SERVICE_PRODUCT_CYCLE_NODE_LINK_GRAPH,
//        attributeNodes = {
//                @NamedAttributeNode(value = "queueTreeNode"),
//                @NamedAttributeNode(value = "workProjectSeries"),
//        }
//)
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

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "queue_tree_node_id")
    @NotAudited
    private QueueTreeNode queueTreeNode;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "work_project_series_id", nullable = false)
    private WorkProjectSeries workProjectSeries;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "outcome_id")
    private CycleSubspanGroup outcome;

    @Column(name = AcademicConstants.SERVICEPRODUCTCYCLENODELINK_COLUMN_SERVICEPRODUCTCYCLETOSTRING_NAME)
    private String serviceProductSeriesToString;

    public WorkProjectSeriesNodeLink(WorkProjectSeries workProjectSeries, CycleSubspanGroup cycleSubspanGroup, QueueTreeNode queueTreeNode) {
        this.workProjectSeries = workProjectSeries;
        this.queueTreeNode = queueTreeNode;
        this.outcome = cycleSubspanGroup;
        this.serviceProductSeriesToString = workProjectSeries.toString();
        workProjectSeries.getWorkProjectSeriesNodeLinks().add(this);
        queueTreeNode.getWorkProjectSeriesNodeLinks().add(this);
    }

    protected WorkProjectSeriesNodeLink() {
    }

    public String getServiceProductCycleToString() {
        return serviceProductSeriesToString;
    }

    public WorkProjectSeriesNodeLink setServiceProductCycleToString(String serviceProductSeriesToString) {
        this.serviceProductSeriesToString = serviceProductSeriesToString;
        return this;
    }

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

    protected WorkProjectSeriesNodeLink setServiceProductCycle(WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
        return this;
    }

    protected WorkProjectSeriesNodeLink setQueueTreeNode(QueueTreeNode queueTreeNode) {
        this.queueTreeNode = queueTreeNode;
        return this;
    }

    public Long getId() {
        return id;
    }

    protected WorkProjectSeriesNodeLink setId(Long id) {
        this.id = id;
        return this;
    }
}

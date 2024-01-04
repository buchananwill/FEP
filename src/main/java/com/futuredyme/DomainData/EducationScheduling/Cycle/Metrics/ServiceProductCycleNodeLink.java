package com.futuredyme.DomainData.EducationScheduling.Cycle.Metrics;

import com.futuredyme.GenericData.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;

import java.util.Objects;

@NamedEntityGraph(
        name = ServiceProductCycleNodeLink.SERVICE_PRODUCT_CYCLE_NODE_LINK_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "queueTreeNode"),
                @NamedAttributeNode(value = "serviceProductSeries", subgraph = "serviceProductSeries.subgraph"),
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceProductSeries.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                )
        }
)
@Entity
@Table(name = AcademicConstants.SERVICEPRODUCTCYCLENODELINK_TABLE_NAME, uniqueConstraints = {
        @UniqueConstraint(name = "uc_serviceproductcyclenodelink", columnNames = {"queue_tree_node_id", "service_product_cycle_id"})
})
public class ServiceProductCycleNodeLink {
    public static final String SERVICE_PRODUCT_CYCLE_NODE_LINK_GRAPH = "ServiceProductCycleNodeLink.graph";
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "queue_tree_node_id")
    private QueueTreeNode queueTreeNode;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "service_product_cycle_id", nullable = false)
    private ServiceProductSeries serviceProductSeries;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "outcome_id")
    private CycleSubspanGroup outcome;

    @Column(name = AcademicConstants.SERVICEPRODUCTCYCLENODELINK_COLUMN_SERVICEPRODUCTCYCLETOSTRING_NAME)
    private String serviceProductSeriesToString;

    public ServiceProductCycleNodeLink(ServiceProductSeries serviceProductSeries, CycleSubspanGroup cycleSubspanGroup) {
        this.serviceProductSeries = serviceProductSeries;
        this.outcome = cycleSubspanGroup;
        this.serviceProductSeriesToString = serviceProductSeries.toString();
    }

    public ServiceProductCycleNodeLink() {
    }

    public String getServiceProductCycleToString() {
        return serviceProductSeriesToString;
    }

    public ServiceProductCycleNodeLink setServiceProductCycleToString(String serviceProductSeriesToString) {
        this.serviceProductSeriesToString = serviceProductSeriesToString;
        return this;
    }

    public CycleSubspanGroup getOutcome() {
        return outcome;
    }

    public ServiceProductCycleNodeLink setOutcome(CycleSubspanGroup outcome) {
        this.outcome = outcome;
        return this;
    }

    @Override
    public int hashCode() {
        return Objects.hash(queueTreeNode, serviceProductSeries);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCycleNodeLink that)) return false;
        return Objects.equals(queueTreeNode, that.getQueueTreeNode()) && Objects.equals(serviceProductSeries, that.getServiceProductCycle());
    }

    public QueueTreeNode getQueueTreeNode() {
        return queueTreeNode;
    }

    public ServiceProductSeries getServiceProductCycle() {
        return serviceProductSeries;
    }

    protected ServiceProductCycleNodeLink setServiceProductCycle(ServiceProductSeries serviceProductSeries) {
        this.serviceProductSeries = serviceProductSeries;
        return this;
    }

    protected ServiceProductCycleNodeLink setQueueTreeNode(QueueTreeNode queueTreeNode) {
        this.queueTreeNode = queueTreeNode;
        return this;
    }

    public Integer getId() {
        return id;
    }

    protected ServiceProductCycleNodeLink setId(Integer id) {
        this.id = id;
        return this;
    }
}

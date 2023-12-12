package com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics;

import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;

import java.util.Objects;

@NamedEntityGraph(
        name = ServiceProductCycleMetric.SERVICE_PRODUCT_CYCLE_METRIC_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "serviceProductCycle", subgraph = "serviceProductCycle.subgraph"),
                @NamedAttributeNode(value = "infinityCostCount"),
                @NamedAttributeNode(value = "finiteCostCount"),
                @NamedAttributeNode(value = "cycleSubspanGroup", subgraph = "cycleSubspanGroup.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceProductCycle.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "serviceProductCycleSchema", subgraph = "serviceProductCycleSchema.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceProductCycleSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name")
                        }
                ),
                @NamedSubgraph(
                        name = "cycleSubspanGroup.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                )
        }
)
@Entity
@Table(name = AcademicConstants.SERVICEPRODUCTCYCLEMETRIC_TABLE_NAME, uniqueConstraints = {
        @UniqueConstraint(name = "uc_serviceproductcyclemetric", columnNames = {"service_product_cycle_id", "cycle_subspan_group_id"})
})
public class ServiceProductCycleMetric {
    public static final String SERVICE_PRODUCT_CYCLE_METRIC_GRAPH = "ServiceProductCycleMetric.graph";
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = AcademicConstants.SERVICEPRODUCTCYCLEMETRIC_COLUMN_ID_NAME, nullable = false)
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST}, optional = false)
    @JoinColumn(name = "service_product_cycle_id", nullable = false)
    private ServiceProductCycle serviceProductCycle;

    @Column(name = AcademicConstants.SERVICEPRODUCTCYCLEMETRIC_COLUMN_INFINITYCOSTCOUNT_NAME)
    private Integer infinityCostCount;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "cycle_subspan_group_id", nullable = false)
    private CycleSubspanGroup cycleSubspanGroup;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "build_metric_id", nullable = false)
    private BuildMetric buildMetric;

    @Column(name = AcademicConstants.SERVICEPRODUCTCYCLEINFINITYCOUNT_COLUMN_FINITECOSTCOUNT_NAME, nullable = false)
    private Integer finiteCostCount;

    public ServiceProductCycleMetric() {
    }

    public ServiceProductCycleMetric(ServiceProductCycle serviceProductCycle, CycleSubspanGroup cycleSubspanGroup, Integer finiteCount, Integer infinityCount) {
        this.cycleSubspanGroup = cycleSubspanGroup;
        this.infinityCostCount = infinityCount;
        this.finiteCostCount = finiteCount;
        this.serviceProductCycle = serviceProductCycle;
    }

    public Integer getFiniteCostCount() {
        return finiteCostCount;
    }

    public ServiceProductCycleMetric setFiniteCostCount(Integer finiteCostCount) {
        this.finiteCostCount = finiteCostCount;
        return this;
    }

    public BuildMetric getBuildMetric() {
        return buildMetric;
    }

    public ServiceProductCycleMetric setBuildMetric(BuildMetric buildMetric) {
        this.buildMetric = buildMetric;
        return this;
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    public ServiceProductCycleMetric setCycleSubspanGroup(CycleSubspanGroup cycleSubspanGroup) {
        this.cycleSubspanGroup = cycleSubspanGroup;
        return this;
    }

    public Integer getInfinityCostCount() {
        return infinityCostCount;
    }

    public ServiceProductCycleMetric setInfinityCostCount(Integer infinityCostCount) {
        this.infinityCostCount = infinityCostCount;
        return this;
    }

    public Integer getId() {
        return id;
    }

    public ServiceProductCycleMetric setId(Integer id) {
        this.id = id;
        return this;
    }

    public ServiceProductCycle getServiceProductCycle() {
        return serviceProductCycle;
    }

    public ServiceProductCycleMetric setServiceProductCycle(ServiceProductCycle serviceProductCycle) {
        this.serviceProductCycle = serviceProductCycle;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCycleMetric that)) return false;
        return Objects.equals(serviceProductCycle, that.getServiceProductCycle()) && Objects.equals(cycleSubspanGroup, that.getCycleSubspanGroup());
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceProductCycle, cycleSubspanGroup);
    }
}

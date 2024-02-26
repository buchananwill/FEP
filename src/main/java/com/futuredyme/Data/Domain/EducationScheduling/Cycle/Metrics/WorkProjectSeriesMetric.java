package com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics;

import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;

import java.util.Objects;

@NamedEntityGraph(
        name = WorkProjectSeriesMetric.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "workProjectSeries", subgraph = "workProjectSeries.subgraph"),
                @NamedAttributeNode(value = "infinityCostCount"),
                @NamedAttributeNode(value = "finiteCostCount"),
                @NamedAttributeNode(value = "cycleSubspanGroup", subgraph = "cycleSubspanGroup.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workProjectSeries.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "workProjectSeriesSchema", subgraph = "workProjectSeriesSchema.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "workProjectSeriesSchema.subgraph",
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
        @UniqueConstraint(name = "uc_serviceproductcyclemetric", columnNames = {"work_project_series_id", "cycle_subspan_group_id"})
})
public class WorkProjectSeriesMetric {
    public static final String GRAPH = "ServiceProductCycleMetric.graph";
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = AcademicConstants.SERVICEPRODUCTCYCLEMETRIC_COLUMN_ID_NAME, nullable = false)
    private Integer id;
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.MERGE, CascadeType.PERSIST}, optional = false)
    @JoinColumn(name = "work_project_series_id", nullable = false)
    private WorkProjectSeries workProjectSeries;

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

    public WorkProjectSeriesMetric() {
    }

    public WorkProjectSeriesMetric(WorkProjectSeries workProjectSeries, CycleSubspanGroup cycleSubspanGroup, Integer finiteCount, Integer infinityCount) {
        this.cycleSubspanGroup = cycleSubspanGroup;
        this.infinityCostCount = infinityCount;
        this.finiteCostCount = finiteCount;
        this.workProjectSeries = workProjectSeries;
    }

    public Integer getFiniteCostCount() {
        return finiteCostCount;
    }

    public WorkProjectSeriesMetric setFiniteCostCount(Integer finiteCostCount) {
        this.finiteCostCount = finiteCostCount;
        return this;
    }

    public BuildMetric getBuildMetric() {
        return buildMetric;
    }

    public WorkProjectSeriesMetric setBuildMetric(BuildMetric buildMetric) {
        this.buildMetric = buildMetric;
        return this;
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    public WorkProjectSeriesMetric setCycleSubspanGroup(CycleSubspanGroup cycleSubspanGroup) {
        this.cycleSubspanGroup = cycleSubspanGroup;
        return this;
    }

    public Integer getInfinityCostCount() {
        return infinityCostCount;
    }

    public WorkProjectSeriesMetric setInfinityCostCount(Integer infinityCostCount) {
        this.infinityCostCount = infinityCostCount;
        return this;
    }

    public Integer getId() {
        return id;
    }

    public WorkProjectSeriesMetric setId(Integer id) {
        this.id = id;
        return this;
    }

    public WorkProjectSeries getServiceProductCycle() {
        return workProjectSeries;
    }

    public WorkProjectSeriesMetric setServiceProductCycle(WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkProjectSeriesMetric that)) return false;
        return Objects.equals(workProjectSeries, that.getServiceProductCycle()) && Objects.equals(cycleSubspanGroup, that.getCycleSubspanGroup());
    }

    @Override
    public int hashCode() {
        return Objects.hash(workProjectSeries, cycleSubspanGroup);
    }
}

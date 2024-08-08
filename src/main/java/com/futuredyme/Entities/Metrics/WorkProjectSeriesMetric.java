package com.futuredyme.Entities.Metrics;

import com.futuredyme.Dto.WorkProjectSeriesMetricDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.util.Objects;

@NamedEntityGraph(
        name = WorkProjectSeriesMetric.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "workProjectSeries", subgraph = "workProjectSeries.subgraph"),
                @NamedAttributeNode(value = "infinityCostCount"),
                @NamedAttributeNode(value = "finiteCostCount"),
                @NamedAttributeNode(value = "cycleSubspanGroup", subgraph = "cycleSubspanGroup.graph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workProjectSeries.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "workProjectSeriesSchema", subgraph = "workProjectSeriesSchema.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "workProjectSeriesSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name")
                        }
                ),
                @NamedSubgraph(
                        name = "cycleSubspanGroup.graph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "size"),
                                @NamedAttributeNode(value = "cycleSubspanJoins", subgraph = "cycleSubspanJoins.subgraph")
                        }

                ),
                @NamedSubgraph(
                        name = "cycleSubspanJoins.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "cycleSubspan"),
                                @NamedAttributeNode(value = "joinOrdinal")
                        }
                )
        }
)
@Entity
@Table(name = AcademicConstants.SERVICEPRODUCTCYCLEMETRIC_TABLE_NAME, uniqueConstraints = {
        @UniqueConstraint(name = "uc_work_project_series_metric", columnNames = {"work_project_series_id", "cycle_subspan_group_id"})
})
@Audited
public class WorkProjectSeriesMetric implements SelfSerializing<WorkProjectSeriesMetric, WorkProjectSeriesMetricDto, Long> {
    public static final String GRAPH = "WorkProjectSeriesMetric.graph";
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_project_series_id", nullable = false)
    private WorkProjectSeries workProjectSeries;

    @Column(name = "infinity_cost_count")
    private Integer infinityCostCount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cycle_subspan_group_id", nullable = false)
    private CycleSubspanGroup cycleSubspanGroup;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "build_metric_id", nullable = false)
    @NotAudited
    private BuildMetric buildMetric;

    @Column(name = "finite_cost_count", nullable = false)
    private Integer finiteCostCount;

    protected WorkProjectSeriesMetric() {
    }

    public WorkProjectSeriesMetric(WorkProjectSeries workProjectSeries, CycleSubspanGroup cycleSubspanGroup, Integer finiteCount, Integer infinityCount, BuildMetric buildMetric) {
        this.cycleSubspanGroup = cycleSubspanGroup;
        this.infinityCostCount = infinityCount;
        this.finiteCostCount = finiteCount;
        this.workProjectSeries = workProjectSeries;
        workProjectSeries.getWorkProjectSeriesMetric().add(this);
        buildMetric.getWorkProjectSeriesMetrics().add(this);
        this.buildMetric = buildMetric;

    }

    public Integer getFiniteCostCount() {
        return finiteCostCount;
    }

    public BuildMetric getBuildMetric() {
        return buildMetric;
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    public Integer getInfinityCostCount() {
        return infinityCostCount;
    }

    public Long getId() {
        return id;
    }

    public WorkProjectSeriesMetric setId(Long id) {
        this.id = id;
        return this;
    }

    public WorkProjectSeries getWorkProjectSeries() {
        return workProjectSeries;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkProjectSeriesMetric that)) return false;
        return Objects.equals(workProjectSeries, that.getWorkProjectSeries()) && Objects.equals(cycleSubspanGroup, that.getCycleSubspanGroup());
    }

    @Override
    public int hashCode() {
        return Objects.hash(workProjectSeries, cycleSubspanGroup);
    }

    @Override
    public WorkProjectSeriesMetricDto convertToDto() {
        return WorkProjectSeriesMetricDto.extract(this);
    }

    public boolean netNegativeAvailability() {
        return getInfinityCostCount() > getFiniteCostCount();
    }

    public Integer netAvailability() {
        return getFiniteCostCount() - getInfinityCostCount();
    }
}

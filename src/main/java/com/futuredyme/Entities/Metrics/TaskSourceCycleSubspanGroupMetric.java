package com.futuredyme.Entities.Metrics;

import com.futuredyme.Dto.WorkProjectSeriesMetricDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.util.Objects;

@Getter
@NamedEntityGraph(
        name = TaskSourceCycleSubspanGroupMetric.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "taskSourceEntity"),
                @NamedAttributeNode(value = "infinityCostCount"),
                @NamedAttributeNode(value = "finiteCostCount"),
                @NamedAttributeNode(value = "cycleSubspanGroup", subgraph = "cycleSubspanGroup.graph")
        },
        subgraphs = {

                @NamedSubgraph(
                        name = "cycleSubspanGroup.graph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "cycleSubspanJoins")
                        }

                )
        }
)
@Entity
@Table(name = AcademicConstants.SERVICEPRODUCTCYCLEMETRIC_TABLE_NAME, uniqueConstraints = {
        @UniqueConstraint(name = "uc_task_source_cycle_subspan_group_metric", columnNames = {"task_source_entity_id", "cycle_subspan_group_id"})
})
@Audited
public class TaskSourceCycleSubspanGroupMetric implements SelfSerializing<TaskSourceCycleSubspanGroupMetric, WorkProjectSeriesMetricDto, Long> {
    public static final String GRAPH = "TaskSourceCycleSubspanGroupMetric.graph";
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_source_entity_id", nullable = false)
    private TaskSourceEntity taskSourceEntity;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cycle_subspan_group_id", nullable = false)
    private CycleSubspanGroup cycleSubspanGroup;

    @Setter
    @Column(name = "infinity_cost_count")
    private Integer infinityCostCount = 0;

    @Setter
    @Column(name = "finite_cost_count", nullable = false)
    private Integer finiteCostCount = 0;

    protected TaskSourceCycleSubspanGroupMetric() {
    }

    public TaskSourceCycleSubspanGroupMetric(TaskSourceEntity taskSourceEntity, CycleSubspanGroup cycleSubspanGroup) {
        this.cycleSubspanGroup = cycleSubspanGroup;
        this.taskSourceEntity = taskSourceEntity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TaskSourceCycleSubspanGroupMetric that)) return false;
        return Objects.equals(taskSourceEntity, that.getTaskSourceEntity()) && Objects.equals(cycleSubspanGroup, that.getCycleSubspanGroup());
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskSourceEntity, cycleSubspanGroup);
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

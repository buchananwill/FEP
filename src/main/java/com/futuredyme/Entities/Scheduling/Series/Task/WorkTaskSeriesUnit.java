package com.futuredyme.Entities.Scheduling.Series.Task;


import com.futuredyme.Dto.Generic.Tertiary.WorkTaskSeriesUnitDto;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Time.CycleSubspan;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@NamedEntityGraph(
        name = WorkTaskSeriesUnit.WORK_TASK_SERIES_UNIT_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "schedule"),
                @NamedAttributeNode(value = "cycleSubspan"),
                @NamedAttributeNode(value = "workTaskSeries", subgraph = "workTaskSeries.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workTaskSeries.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("id"),
                                @NamedAttributeNode(value = "workProjectSeries")
                        }
                )
          
        }
)
@Entity
@Table(name = "work_task_series_unit", uniqueConstraints = {
        @UniqueConstraint(name = "uc_work_task_series_unit", columnNames = {"work_task_series_id", "cycle_subspan_id"})
})
@Audited
public class WorkTaskSeriesUnit {
    public static final String WORK_TASK_SERIES_UNIT_GRAPH = "WorkTaskSeriesUnit.graph";
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private Schedule schedule;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_task_series_id")
    private WorkTaskSeries workTaskSeries;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;

    @OneToMany(mappedBy = "workTaskSeriesUnit", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<WorkTaskSeriesUnitEnrollment> workTaskSeriesUnitEnrollments = new LinkedHashSet<>();

    /**
     * For Hibernate.
     * */
    protected WorkTaskSeriesUnit() {
    }

    public WorkTaskSeriesUnit(WorkTaskSeries workTaskSeries, CycleSubspan cycleSubspan) {
        this.workTaskSeries = workTaskSeries;
        this.cycleSubspan = cycleSubspan;
        this.schedule = workTaskSeries.getSchedule();
    }

    public Set<WorkTaskSeriesUnitEnrollment> getWorkTaskSeriesUnitEnrollments() {
        return workTaskSeriesUnitEnrollments;
    }

    @Override
    public int hashCode() {
        return Objects.hash(workTaskSeries, cycleSubspan);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskSeriesUnit that)) return false;
        if (id != null && that.getId() != null) return (id.equals(that.getId()));
        return Objects.equals(workTaskSeries, that.getWorkTaskSeries()) && Objects.equals(cycleSubspan, that.getCycleSubspan());
    }

    public Long getId() {
        return id;
    }

    public WorkTaskSeries getWorkTaskSeries() {
        return workTaskSeries;
    }

    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public WorkTaskSeriesUnitDto convertToDto() {


        return new WorkTaskSeriesUnitDto(
                getId(),
                getSchedule().getId(),
                getCycleSubspan().getId()
        );
    }

    public Schedule getSchedule() {
        return schedule;
    }

    protected void setSchedule(Schedule schedule) {
        if (this.schedule != null) {
            this.schedule.getWorkTaskSeriesUnits().remove(this);
        }
        this.schedule = schedule;
    }

    protected WorkTaskSeriesUnitEnrollment addEnrollment(UserRole userRole) {
        WorkTaskSeriesUnitEnrollment workTaskSeriesUnitEnrollment = new WorkTaskSeriesUnitEnrollment(userRole, this);
        this.workTaskSeriesUnitEnrollments.add(workTaskSeriesUnitEnrollment);
        return workTaskSeriesUnitEnrollment;
    }
}

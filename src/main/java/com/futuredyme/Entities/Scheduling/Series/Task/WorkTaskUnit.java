package com.futuredyme.Entities.Scheduling.Series.Task;


import com.futuredyme.Dto.Generic.Tertiary.WorkTaskUnitDto;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Time.CycleSubspan;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@NamedEntityGraph(
        name = WorkTaskUnit.WORK_TASK_SERIES_UNIT_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "schedule"),
                @NamedAttributeNode(value = "cycleSubspan"),
                @NamedAttributeNode(value = "workTask", subgraph = "workTaskSeries.subgraph")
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
public class WorkTaskUnit {
    public static final String WORK_TASK_SERIES_UNIT_GRAPH = "WorkTaskSeriesUnit.graph";
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private Schedule schedule;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_task_series_id")
    private WorkTask workTask;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;

    @OneToMany(mappedBy = "workTaskUnit", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Set<WorkTaskSeriesUnitEnrollment> workTaskSeriesUnitEnrollments = new LinkedHashSet<>();

    /**
     * For Hibernate.
     * */
    protected WorkTaskUnit() {
    }

    public WorkTaskUnit(WorkTask workTask, CycleSubspan cycleSubspan) {
        this.workTask = workTask;
        this.cycleSubspan = cycleSubspan;
        this.schedule = workTask.getSchedule();
    }

    public Set<WorkTaskSeriesUnitEnrollment> getWorkTaskSeriesUnitEnrollments() {
        return workTaskSeriesUnitEnrollments;
    }

    @Override
    public int hashCode() {
        return Objects.hash(workTask, cycleSubspan);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskUnit that)) return false;
        if (id != null && that.getId() != null) return (id.equals(that.getId()));
        return Objects.equals(workTask, that.getWorkTaskSeries()) && Objects.equals(cycleSubspan, that.getCycleSubspan());
    }

    public Long getId() {
        return id;
    }

    public WorkTask getWorkTaskSeries() {
        return workTask;
    }

    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public WorkTaskUnitDto convertToDto() {


        return new WorkTaskUnitDto(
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
            this.schedule.getWorkTaskUnits().remove(this);
        }
        this.schedule = schedule;
    }

    protected WorkTaskSeriesUnitEnrollment addEnrollment(UserRole userRole) {
        WorkTaskSeriesUnitEnrollment workTaskSeriesUnitEnrollment = new WorkTaskSeriesUnitEnrollment(userRole, this);
        this.workTaskSeriesUnitEnrollments.add(workTaskSeriesUnitEnrollment);
        return workTaskSeriesUnitEnrollment;
    }
}

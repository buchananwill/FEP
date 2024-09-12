package com.futuredyme.Entities.Scheduling.Series.Task;

import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "work_task_series_enrollment")
@Audited
public class WorkTaskSeriesEnrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    private UserRole userRole;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_series_id", nullable = false)
    private WorkTaskSeries workTaskSeries;

    protected WorkTaskSeriesEnrollment() {
    }

    public WorkTaskSeriesEnrollment(UserRole userRole, WorkTaskSeries workTaskSeries) {
        this.userRole = userRole;
        this.workTaskSeries = workTaskSeries;
        workTaskSeries.getWorkTaskSeriesUnits().forEach(unit -> unit.addEnrollment(userRole));
    }

    public WorkTaskSeries getWorkTaskSeries() {
        return workTaskSeries;
    }

    public void setWorkTaskSeries(WorkTaskSeries workTaskSeries) {
        this.workTaskSeries = workTaskSeries;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    public void setUserRole(UserRole userRole) {
        this.userRole = userRole;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}
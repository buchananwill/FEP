package com.futuredyme.Entities.Scheduling.Series.Task;

import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesEnrollment;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "work_task_series_enrollment")
@Audited
public class WorkTaskSeriesEnrollment {
    @ManyToOne
    @JoinColumn(name = "work_project_series_enrollment_id")
    private WorkProjectSeriesEnrollment workProjectSeriesEnrollment;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    private UserRole userRole;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_series_id", nullable = false)
    private WorkTaskSeries workTaskSeries;

    @OneToMany(mappedBy = "workTaskSeriesEnrollment", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskSeriesUnitEnrollment> workTaskSeriesUnitEnrollments = new LinkedHashSet<>();

    protected WorkTaskSeriesEnrollment() {
    }

    protected WorkTaskSeriesEnrollment(UserRole userRole, WorkTaskSeries workTaskSeries) {
        this.userRole = userRole;
        this.workTaskSeries = workTaskSeries;
        workTaskSeries.getWorkTaskSeriesUnits()
                .stream()
                .map(unit -> unit.addEnrollment(userRole))
                .forEach(workTaskSeriesUnitEnrollment -> {
            workTaskSeriesUnitEnrollments.add(workTaskSeriesUnitEnrollment);
            workTaskSeriesUnitEnrollment.setWorkTaskSeriesEnrollment(this);
        });
    }

    public Set<WorkTaskSeriesUnitEnrollment> getWorkTaskSeriesUnitEnrollments() {
        return workTaskSeriesUnitEnrollments;
    }

    public void setWorkTaskSeriesUnitEnrollments(Set<WorkTaskSeriesUnitEnrollment> workTaskSeriesUnitEnrollments) {
        this.workTaskSeriesUnitEnrollments = workTaskSeriesUnitEnrollments;
    }

    public WorkProjectSeriesEnrollment getWorkProjectSeriesEnrollment() {
        return workProjectSeriesEnrollment;
    }

    public void setWorkProjectSeriesEnrollment(WorkProjectSeriesEnrollment workProjectSeriesEnrollment) {
        this.workProjectSeriesEnrollment = workProjectSeriesEnrollment;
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
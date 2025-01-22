package com.futuredyme.Entities.Scheduling.Series.Task;

import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectEnrollment;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "work_task_enrollment")
@Audited
public class WorkTaskEnrollment {
    @ManyToOne
    @JoinColumn(name = "work_project_enrollment_id")
    private WorkProjectEnrollment workProjectEnrollment;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    private UserRole userRole;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_id", nullable = false)
    private WorkTask workTask;

    @OneToMany(mappedBy = "workTaskEnrollment", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskUnitEnrollment> workTaskUnitEnrollments = new LinkedHashSet<>();

    protected WorkTaskEnrollment() {
    }

    protected WorkTaskEnrollment(UserRole userRole, WorkTask workTask) {
        this.userRole = userRole;
        this.workTask = workTask;
        workTask.getWorkTaskUnits()
                .stream()
                .map(unit -> unit.addEnrollment(userRole))
                .forEach(workTaskUnitEnrollment -> {
            workTaskUnitEnrollments.add(workTaskUnitEnrollment);
            workTaskUnitEnrollment.setWorkTaskEnrollment(this);
        });
    }

    public Set<WorkTaskUnitEnrollment> getWorkTaskUnitEnrollments() {
        return workTaskUnitEnrollments;
    }

    public void setWorkTaskUnitEnrollments(Set<WorkTaskUnitEnrollment> workTaskUnitEnrollments) {
        this.workTaskUnitEnrollments = workTaskUnitEnrollments;
    }

    public WorkProjectEnrollment getWorkProjectEnrollment() {
        return workProjectEnrollment;
    }

    public void setWorkProjectEnrollment(WorkProjectEnrollment workProjectEnrollment) {
        this.workProjectEnrollment = workProjectEnrollment;
    }

    public WorkTask getWorkTask() {
        return workTask;
    }

    public void setWorkTask(WorkTask workTask) {
        this.workTask = workTask;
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
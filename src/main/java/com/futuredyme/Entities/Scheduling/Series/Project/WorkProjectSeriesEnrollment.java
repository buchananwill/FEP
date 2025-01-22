package com.futuredyme.Entities.Scheduling.Series.Project;

import com.futuredyme.Dto.WorkProjectSeriesEnrollmentDto;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskEnrollment;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "work_project_enrollment"
)
@Audited
public class WorkProjectSeriesEnrollment implements LongIdentifiable, IntersectionEntityRead<UserRole, WorkProject>, SelfSerializing<WorkProjectSeriesEnrollment, WorkProjectSeriesEnrollmentDto, Long> {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserRole userRole;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_project_id", nullable = false)
    private WorkProject workProject;

    @Column(name = "thru_date")
    private LocalDate thruDate;

    @Column(name = "from_date")
    private LocalDate fromDate;

    @OneToMany(mappedBy = "workProjectSeriesEnrollment", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskEnrollment> workTaskEnrollments = new LinkedHashSet<>();

    protected WorkProjectSeriesEnrollment(UserRole userRole, WorkProject workProject, LocalDate fromDate) {
        this.fromDate = fromDate;
        this.workProject = workProject;
        setUserRole(userRole);
    }

    protected WorkProjectSeriesEnrollment() {
    }

    public Set<WorkTaskEnrollment> getWorkTaskEnrollments() {
        return workTaskEnrollments;
    }

    public void setWorkTaskEnrollments(Set<WorkTaskEnrollment> workTaskEnrollments) {
        this.workTaskEnrollments = workTaskEnrollments;
    }

    @Override
    public int hashCode() {
        return Objects.hash(userRole, workProject, fromDate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkProjectSeriesEnrollment that)) return false;
        return Objects.equals(userRole, that.getUserRole()) && Objects.equals(workProject, that.getWorkProjectSeries()) && Objects.equals(fromDate, that.getFromDate());
    }

    public UserRole getUserRole() {
        return userRole;
    }

    protected void setUserRole(UserRole userRole) {
        this.userRole = userRole;
        workProject.getWorkTaskSetView()
                .stream()
                .map(workTask -> workTask.addEnrollment(userRole))
                .forEach(workTaskEnrollment -> {
                    workTaskEnrollment.setWorkProjectSeriesEnrollment(this);
                    workTaskEnrollments.add(workTaskEnrollment);
                });


    }

    public WorkProject getWorkProjectSeries() {
        return workProject;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }

    public void setServiceProductCycle(WorkProject workProject) {
        this.workProject = workProject;
    }

    public LocalDate getThruDate() {
        return thruDate;
    }

    public void setThruDate(LocalDate thruDate) {
        this.thruDate = thruDate;
    }

    public Long getId() {
        return id;
    }

    @Override
    public UserRole getEntityA() {
        return getUserRole();
    }

    @Override
    public WorkProject getEntityB() {
        return getWorkProjectSeries();
    }

    @Override
    public WorkProjectSeriesEnrollmentDto convertToDto() {
        return WorkProjectSeriesEnrollmentDto.extract(this);
    }
}
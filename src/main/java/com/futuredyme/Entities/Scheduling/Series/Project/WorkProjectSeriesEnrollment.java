package com.futuredyme.Entities.Scheduling.Series.Project;

import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesEnrollment;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesUnitEnrollment;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "work_project_series_enrollment"
)
@Audited
public class WorkProjectSeriesEnrollment implements LongIdentifiable, IntersectionEntityRead<UserRole, WorkProjectSeries>, SelfSerializing<WorkProjectSeriesEnrollment, WorkProjectSeriesEnrollmentDto, Long> {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserRole userRole;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_project_series_id", nullable = false)
    private WorkProjectSeries workProjectSeries;

    @Column(name = "thru_date")
    private LocalDate thruDate;

    @Column(name = "from_date")
    private LocalDate fromDate;

    @OneToMany(mappedBy = "workProjectSeriesEnrollment", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskSeriesEnrollment> workTaskSeriesEnrollments = new LinkedHashSet<>();

    public WorkProjectSeriesEnrollment(UserRole userRole, WorkProjectSeries workProjectSeries, LocalDate fromDate) {
        this.fromDate = fromDate;
        this.workProjectSeries = workProjectSeries;
        setUserRole(userRole);
    }

    public WorkProjectSeriesEnrollment() {
    }

    public Set<WorkTaskSeriesEnrollment> getWorkTaskSeriesEnrollments() {
        return workTaskSeriesEnrollments;
    }

    public void setWorkTaskSeriesEnrollments(Set<WorkTaskSeriesEnrollment> workTaskSeriesEnrollments) {
        this.workTaskSeriesEnrollments = workTaskSeriesEnrollments;
    }

    @Override
    public int hashCode() {
        return Objects.hash(userRole, workProjectSeries, fromDate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkProjectSeriesEnrollment that)) return false;
        return Objects.equals(userRole, that.getUserRole()) && Objects.equals(workProjectSeries, that.getWorkProjectSeries()) && Objects.equals(fromDate, that.getFromDate());
    }

    public UserRole getUserRole() {
        return userRole;
    }

    protected void setUserRole(UserRole userRole) {
        this.userRole = userRole;
        workProjectSeries.getWorkTaskSeriesSetView().stream().map(workTaskSeries ->
                        workTaskSeries.addEnrollment(userRole)
                )
                .forEach(workTaskSeriesEnrollment -> {
                    workTaskSeriesEnrollment.setWorkProjectSeriesEnrollment(this);
                    workTaskSeriesEnrollments.add(workTaskSeriesEnrollment);
                });


    }

    public WorkProjectSeries getWorkProjectSeries() {
        return workProjectSeries;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }

    public void setServiceProductCycle(WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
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
    public WorkProjectSeries getEntityB() {
        return getWorkProjectSeries();
    }

    @Override
    public WorkProjectSeriesEnrollmentDto convertToDto() {
        return WorkProjectSeriesEnrollmentDto.extract(this);
    }
}
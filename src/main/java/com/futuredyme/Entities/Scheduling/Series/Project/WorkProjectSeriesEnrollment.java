package com.futuredyme.Entities.Scheduling.Series.Project;

import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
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
public class WorkProjectSeriesEnrollment implements LongIdentifiable, IntersectionEntityRead<UserRole, WorkProjectSeries> {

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

    public WorkProjectSeriesEnrollment(UserRole userRole, WorkProjectSeries workProjectSeries, LocalDate fromDate) {
        setUserRole(userRole);
        this.fromDate = fromDate;
        this.workProjectSeries = workProjectSeries;
    }

    public WorkProjectSeriesEnrollment() {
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
        workProjectSeries.getWorkTaskSeriesSetView().forEach(workTaskSeries ->
                        workTaskSeries.addEnrollment(userRole)
                );


    }

    public WorkProjectSeries getWorkProjectSeries() {
        return workProjectSeries;
    }

    public void setServiceProductCycle(WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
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
}
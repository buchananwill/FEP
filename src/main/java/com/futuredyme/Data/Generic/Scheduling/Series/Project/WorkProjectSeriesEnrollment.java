package com.futuredyme.Data.Generic.Scheduling.Series.Project;

import com.futuredyme.Data.Generic.Interfaces.IntersectionEntityRead;
import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Roles.Party.UserRole.UserRole;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnitEnrollment;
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
    @OneToMany(mappedBy = "workProjectSeriesEnrollment", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskSeriesUnitEnrollment> workTaskSeriesUnitEnrollments = new LinkedHashSet<>();
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserRole userRole;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "work_project_series_id")
    private WorkProjectSeries workProjectSeries;
    @Column(name = "thru_date")
    private LocalDate thruDate;
    @Column(name = "from_date")
    private LocalDate fromDate;

    public WorkProjectSeriesEnrollment(UserRole userRole, WorkProjectSeries workProjectSeries, LocalDate fromDate) {
        this.fromDate = fromDate;
        this.workProjectSeries = workProjectSeries;
        setUserPartyRole(userRole);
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

    protected void setUserPartyRole(UserRole userRole) {
        this.userRole = userRole;
        workProjectSeries.getWorkTaskSeriesSetView().forEach(workTaskSeries ->
                        workTaskSeries.getCycleSubspanGroup().getCycleSubSpans().forEach(cycleSubspan -> workTaskSeriesUnitEnrollments.add(
                                new WorkTaskSeriesUnitEnrollment(
                                        this,
                                        userRole,
                                        cycleSubspan,
                                        workProjectSeries.getSchedule()
                                )
                )
        )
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

    public Set<WorkTaskSeriesUnitEnrollment> getServiceProductEnrollments() {
        return workTaskSeriesUnitEnrollments;
    }

    public void setServiceProductEnrollments(Set<WorkTaskSeriesUnitEnrollment> workTaskSeriesUnitEnrollments) {
        this.workTaskSeriesUnitEnrollments = workTaskSeriesUnitEnrollments;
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
    public UserRole getFirstType() {
        return getUserRole();
    }

    @Override
    public WorkProjectSeries getSecondType() {
        return getWorkProjectSeries();
    }
}
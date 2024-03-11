package com.futuredyme.Data.Generic.Scheduling.Series.Project;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Roles.Party.UserRole;
import com.futuredyme.Data.Generic.Scheduling.Series.Task.WorkTaskSeriesUnitPurchase;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "work_project_series_purchase", uniqueConstraints = {
        @UniqueConstraint(name = "uc_work_project_series_purchase", columnNames = {"work_project_series_id"})
})

public class WorkProjectSeriesPurchase implements LongIdentifiable {
    @OneToMany(mappedBy = "workProjectSeriesPurchase", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskSeriesUnitPurchase> workProjectPurchases = new LinkedHashSet<>();
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "user_role_party_id", nullable = false)
    private UserRole userRole;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "work_project_series_id")
    private WorkProjectSeries workProjectSeries;
    @Column(name = "thru_date")
    private LocalDate thruDate;
    @Column(name = "from_date")
    private LocalDate fromDate;

    public WorkProjectSeriesPurchase(UserRole userRole, WorkProjectSeries workProjectSeries, LocalDate fromDate) {
        this.fromDate = fromDate;
        this.workProjectSeries = workProjectSeries;
        setUserPartyRole(userRole);
    }

    public WorkProjectSeriesPurchase() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(userRole, workProjectSeries, fromDate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkProjectSeriesPurchase that)) return false;
        return Objects.equals(userRole, that.getUserPartyRole()) && Objects.equals(workProjectSeries, that.getServiceProductCycle()) && Objects.equals(fromDate, that.getFromDate());
    }

    public UserRole getUserPartyRole() {
        return userRole;
    }

    protected void setUserPartyRole(UserRole userRole) {
        this.userRole = userRole;
        workProjectSeries.getWorkTaskSeriesSetView().forEach(serviceProduct -> {
                    serviceProduct.getCycleSubspanGroup().getCycleSubSpans().forEach(cycleSubspan -> workProjectPurchases.add(
                                    new WorkTaskSeriesUnitPurchase(
                                            this,
                                            userRole,
                                            cycleSubspan
                                    )
                            )
                    );
                }
        );
    }

    public WorkProjectSeries getServiceProductCycle() {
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

    public Set<WorkTaskSeriesUnitPurchase> getServiceProductPurchases() {
        return workProjectPurchases;
    }

    public void setServiceProductPurchases(Set<WorkTaskSeriesUnitPurchase> workProjectPurchases) {
        this.workProjectPurchases = workProjectPurchases;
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
}
package com.futuredyme.Data.Generic.Scheduling.Series.Task;


import com.futuredyme.Data.Generic.Calendar.Schedule;
import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Roles.ProviderRole;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import jakarta.persistence.*;

import java.util.Objects;
@NamedEntityGraph(
        name = WorkTaskSeriesUnit.WORK_TASK_SERIES_UNIT_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "schedule"),
                @NamedAttributeNode(value = "cycleSubspan"),
                @NamedAttributeNode(value = "providerRole"),
                @NamedAttributeNode(value = "workTaskSeries", subgraph = "workTaskSeries.subgraph"),
                @NamedAttributeNode(value = "party")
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
        @UniqueConstraint(name = "uc_work_task_series_unit", columnNames = {"schedule_id", "cycle_subspan_id", "party_id"})
})
public class WorkTaskSeriesUnit {
    public static final String WORK_TASK_SERIES_UNIT_GRAPH = "WorkTaskSeriesUnit.graph";
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private Schedule schedule;
    @ManyToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "work_task_series_id")
    private WorkTaskSeries workTaskSeries;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;
    @ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.MERGE)
    @JoinColumn(name = "provider_party_role_id")
    private ProviderRole providerRole;
    @ManyToOne(optional = false, fetch = FetchType.LAZY, cascade = CascadeType.MERGE)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    public WorkTaskSeriesUnit() {
    }

    public WorkTaskSeriesUnit(WorkTaskSeries workTaskSeries, CycleSubspan cycleSubspan) {
        this.workTaskSeries = workTaskSeries;
        this.cycleSubspan = cycleSubspan;
        this.providerRole = workTaskSeries.getProviderPartyRole();
        setSchedule(workTaskSeries.getSchedule());
        setParty(workTaskSeries.getProviderParty());
    }

    @Override
    public int hashCode() {
        return Objects.hash(schedule, workTaskSeries, cycleSubspan, providerRole);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskSeriesUnit that)) return false;
        return Objects.equals(schedule, that.getSchedule()) && Objects.equals(workTaskSeries, that.getServiceProduct()) && Objects.equals(cycleSubspan, that.getCycleSubspan()) && Objects.equals(providerRole, that.getProviderPartyRole());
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

    public Party getParty() {
        return party;
    }

    protected void setParty(Party party) {
        this.party = party;
    }

    public ProviderRole getProviderPartyRole() {
        return providerRole;
    }

    protected void setProviderPartyRole(ProviderRole providerRole) {
        this.providerRole = providerRole;
    }

    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }

    protected void setCycleSubspan(CycleSubspan cycleSubspan) {
        this.cycleSubspan = cycleSubspan;
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public WorkTaskSeries getServiceProduct() {
        return workTaskSeries;
    }

    protected void setServiceProduct(WorkTaskSeries workTaskSeries) {
        this.workTaskSeries = workTaskSeries;
    }

    /**
     * USED WHEN CHANGING THE PROVIDER ASSIGNED TO A PRODUCT.
     * CALLED WITHIN THE SERVICE PRODUCT OBJECT SO CANNOT MODIFY BACK IN THAT DIRECTION.
     * */
    public void setToNull() {
        this.workTaskSeries = null;
        if (this.schedule != null)
            this.schedule.getWorkTaskSeriesUnits().remove(this);
        this.schedule = null;
    }
}

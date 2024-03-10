package com.futuredyme.Data.Generic.Scheduling.Series.Task;

import com.futuredyme.Data.Generic.Calendar.Schedule;
import com.futuredyme.Data.Generic.Roles.Party.UserRole;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeriesPurchase;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import jakarta.persistence.*;

import java.util.Objects;



@NamedQuery(
        name = WorkTaskSeriesUnitPurchase.FIND_BY_SCHEDULE_ID_AND_USER_PARTY_ROLE_ID,
        query = "select spp from WorkTaskSeriesUnitPurchase spp " +
                "join Schedule s on s = spp.schedule " +
                "join UserRole upr on upr = spp.userRole " +
                "where s.id = :scheduleId " +
                "and upr.id = :userPartyRoleId"
)
@NamedEntityGraphs(
        @NamedEntityGraph(
                name = WorkTaskSeriesUnitPurchase.WORK_TASK_SERIES_UNIT_PURCHASE_GRAPH,
                attributeNodes = {
                        @NamedAttributeNode(value = "schedule"),
                        @NamedAttributeNode(value = "userRole"),
                        @NamedAttributeNode(value = "workProjectSeriesPurchase", subgraph = "workProjectSeriesPurchase.subgraph"),
                        @NamedAttributeNode(value = "cycleSubspan")
                },
                subgraphs = {


                        @NamedSubgraph(
                                name = "workProjectSeriesPurchase.subgraph",
                                attributeNodes = {
                                        @NamedAttributeNode(value = "workProjectSeries")
                                }
                        )
                }
        )
)
@Entity
@Table(name = "work_task_series_unit_purchase", uniqueConstraints = {
        @UniqueConstraint(name = "uc_service_product_purchase", columnNames = {"schedule_id", "work_project_series_purchase_id", "cycle_subspan_id"})
})
public class WorkTaskSeriesUnitPurchase {
    public static final String FIND_BY_SCHEDULE_ID_AND_USER_PARTY_ROLE_ID = "WorkTaskSeriesUnitPurchase.findByScheduleIdAndUserPartyRoleId";
    public static final String WORK_TASK_SERIES_UNIT_PURCHASE_GRAPH = "WorkTaskSeriesUnitPurchase.graph";
    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "work_project_series_purchase_id")
    private WorkProjectSeriesPurchase workProjectSeriesPurchase;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserRole userRole;

    public WorkProjectSeriesPurchase getServiceProductCyclePurchase() {
        return workProjectSeriesPurchase;
    }

    public void setServiceProductCyclePurchase(WorkProjectSeriesPurchase workProjectSeriesPurchase) {
        this.workProjectSeriesPurchase = workProjectSeriesPurchase;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskSeriesUnitPurchase that)) return false;
        return Objects.equals(schedule, that.getSchedule())
                && Objects.equals(workProjectSeriesPurchase, that.getServiceProductCyclePurchase())
                && Objects.equals(cycleSubspan, that.getCycleSubspan());
    }

    @Override
    public int hashCode() {
        return Objects.hash(schedule, workProjectSeriesPurchase, cycleSubspan);
    }

    public WorkTaskSeriesUnitPurchase() {
    }

    public WorkTaskSeriesUnitPurchase(WorkProjectSeriesPurchase serviceProductSeriesEnrollment, UserRole userRole, CycleSubspan cycleSubspan) {
        setServiceProductCyclePurchase(serviceProductSeriesEnrollment);
        setUserPartyRole(userRole);
        setCycleSubspan(cycleSubspan);
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public void setSchedule(Schedule schedule) {
        if (this.schedule != null) {
            this.schedule.getServiceProductEnrollments().remove(this);
        }
        this.schedule = schedule;
    }

    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }

    protected void setCycleSubspan(CycleSubspan cycleSubspan) {
        this.cycleSubspan = cycleSubspan;
    }

    public UserRole getUserPartyRole() {
        return userRole;
    }

    protected void setUserPartyRole(UserRole userRole) {
        this.userRole = userRole;
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

}
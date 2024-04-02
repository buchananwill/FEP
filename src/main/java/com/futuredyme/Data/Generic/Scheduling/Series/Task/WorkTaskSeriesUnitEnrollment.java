package com.futuredyme.Data.Generic.Scheduling.Series.Task;

import com.futuredyme.Data.Generic.Calendar.Schedule;
import com.futuredyme.Data.Generic.Interfaces.IntersectionEntityRead;
import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Roles.Party.UserRole.UserRole;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeriesEnrollment;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.Objects;

//@SuppressWarnings("JpaEntityGraphsInspection")
@Entity
@Table(name = "work_task_series_unit_enrollment", uniqueConstraints = {
        @UniqueConstraint(name = "uc_work_task_series_unit_enrollment", columnNames = {"schedule_id", "cycle_subspan_id", "party_id"})
})
@NamedQuery(
        name = WorkTaskSeriesUnitEnrollment.FIND_BY_SCHEDULE_ID_AND_USER_ROLE_PARTY_ID,
        query = "select wtsue from WorkTaskSeriesUnitEnrollment wtsue " +
                "join Schedule s on s = wtsue.schedule " +
                "join UserRole upr on upr = wtsue.userRole " +
                "where s.id = :scheduleId " +
                "and upr.id = :userPartyRoleId"
)
@NamedEntityGraphs(
        @NamedEntityGraph(
                name = WorkTaskSeriesUnitEnrollment.WORK_TASK_SERIES_UNIT_GRAPH,
                attributeNodes = {
                        @NamedAttributeNode(value = "schedule"),
                        @NamedAttributeNode(value = "userRole"),
                        @NamedAttributeNode(value = "workProjectSeriesEnrollment", subgraph = "workProjectSeriesEnrollment.subgraph"),
                        @NamedAttributeNode(value = "cycleSubspan")
                },
                subgraphs = {
                        @NamedSubgraph(
                                name = "workProjectSeriesEnrollment.subgraph",
                                attributeNodes = {
                                        @NamedAttributeNode(value = "workProjectSeries")
                                }
                        ),

                }
        )
)
@Audited
public class WorkTaskSeriesUnitEnrollment implements IntersectionEntityRead<Party, CycleSubspan> {
    public static final String FIND_BY_SCHEDULE_ID_AND_USER_ROLE_PARTY_ID = "WorkTaskSeriesUnitEnrollment.findByScheduleIdAndUserPartyRoleId";
    public static final String WORK_TASK_SERIES_UNIT_GRAPH = "WorkTaskSeriesUnitEnrollment.graph";
    @ManyToOne(cascade = CascadeType.PERSIST, optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "work_project_series_enrollment_id", nullable = false)
    private WorkProjectSeriesEnrollment workProjectSeriesEnrollment;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserRole userRole;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    public WorkProjectSeriesEnrollment getServiceProductCycleEnrollment() {
        return workProjectSeriesEnrollment;
    }

    public void setServiceProductSeriesEnrollment(WorkProjectSeriesEnrollment workProjectSeriesEnrollment) {
        this.workProjectSeriesEnrollment = workProjectSeriesEnrollment;
    }

    public Party getParty() {
        return party;
    }

    private void setParty(Party party) {
        this.party = party;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskSeriesUnitEnrollment that)) return false;
        return Objects.equals(schedule, that.getSchedule()) && Objects.equals(workProjectSeriesEnrollment, that.getServiceProductCycleEnrollment()) && Objects.equals(cycleSubspan, that.getCycleSubspan()) && Objects.equals(userRole, that.getUserPartyRole());
    }

    @Override
    public int hashCode() {
        return Objects.hash(schedule, workProjectSeriesEnrollment, cycleSubspan, userRole);
    }

    public WorkTaskSeriesUnitEnrollment(WorkProjectSeriesEnrollment workProjectSeriesEnrollment, UserRole userRole, CycleSubspan cycleSubspan, Schedule schedule) {
        setServiceProductSeriesEnrollment(workProjectSeriesEnrollment);
        setUserPartyRole(userRole);
        setCycleSubspan(cycleSubspan);
        setSchedule(schedule);
    }

    /**
     * Hibernate ONLY.
     * */
    protected WorkTaskSeriesUnitEnrollment() {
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
        setParty(userRole.getParty());
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    @Override
    public Party getFirstType() {
        return getParty();
    }

    @Override
    public CycleSubspan getSecondType() {
        return getCycleSubspan();
    }
}
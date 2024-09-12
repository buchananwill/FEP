package com.futuredyme.Entities.Scheduling.Series.Task;

import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Time.CycleSubspan;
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
                "and upr.id = :userRoleId"
)
@NamedEntityGraphs(
        @NamedEntityGraph(
                name = WorkTaskSeriesUnitEnrollment.WORK_TASK_SERIES_UNIT_GRAPH,
                attributeNodes = {
                        @NamedAttributeNode(value = "schedule"),
                        @NamedAttributeNode(value = "userRole"),
                        @NamedAttributeNode(value = "cycleSubspan")
                }
        )
)
@Audited
public class WorkTaskSeriesUnitEnrollment implements IntersectionEntityRead<Party, CycleSubspan> {
    public static final String FIND_BY_SCHEDULE_ID_AND_USER_ROLE_PARTY_ID = "WorkTaskSeriesUnitEnrollment.findByScheduleIdAndUserRoleId";
    public static final String WORK_TASK_SERIES_UNIT_GRAPH = "WorkTaskSeriesUnitEnrollment.graph";
    @ManyToOne(cascade = CascadeType.PERSIST, optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_series_unit_id", nullable = false)
    private WorkTaskSeriesUnit workTaskSeriesUnit;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_series_enrollment_id", nullable = false)
    private WorkTaskSeriesEnrollment workTaskSeriesEnrollment;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "user_role_id", nullable = false)
    private UserRole userRole;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    public WorkTaskSeriesEnrollment getWorkTaskSeriesEnrollment() {
        return workTaskSeriesEnrollment;
    }

    public void setWorkTaskSeriesEnrollment(WorkTaskSeriesEnrollment workTaskSeriesEnrollment) {
        this.workTaskSeriesEnrollment = workTaskSeriesEnrollment;
    }

    public WorkTaskSeriesUnit getWorkTaskSeriesUnit() {
        return workTaskSeriesUnit;
    }

    public WorkTaskSeriesUnitEnrollment(UserRole userRole, WorkTaskSeriesUnit workTaskSeriesUnit) {
        this.userRole = userRole;
        this.workTaskSeriesUnit = workTaskSeriesUnit;
        this.cycleSubspan = workTaskSeriesUnit.getCycleSubspan();
        this.schedule = workTaskSeriesUnit.getSchedule();
        this.party = userRole.getParty();
    }

    /**
     * Hibernate ONLY.
     * */
    protected WorkTaskSeriesUnitEnrollment() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(workTaskSeriesUnit, cycleSubspan, userRole);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkTaskSeriesUnitEnrollment that)) return false;
        return Objects.equals(schedule, that.getSchedule())
                && Objects.equals(cycleSubspan, that.getCycleSubspan())
                && Objects.equals(userRole, that.getUserRole());
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }

    protected void setCycleSubspan(CycleSubspan cycleSubspan) {
        this.cycleSubspan = cycleSubspan;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    protected void setUserRole(UserRole userRole) {
        this.userRole = userRole;
        setParty(userRole.getParty());
    }

    public void setSchedule(Schedule schedule) {
        if (this.schedule != null) {
            this.schedule.getServiceProductEnrollments().remove(this);
        }
        this.schedule = schedule;
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    @Override
    public Party getEntityA() {
        return getParty();
    }

    public Party getParty() {
        return party;
    }

    private void setParty(Party party) {
        this.party = party;
    }

    @Override
    public CycleSubspan getEntityB() {
        return getCycleSubspan();
    }
}
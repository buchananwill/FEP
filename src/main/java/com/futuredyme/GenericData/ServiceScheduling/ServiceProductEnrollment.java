package com.futuredyme.GenericData.ServiceScheduling;

import com.futuredyme.GenericData.Calendar.Schedule;
import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;
import jakarta.persistence.*;

import java.util.Objects;

@SuppressWarnings("JpaEntityGraphsInspection")
@Entity
@Table(name = "service_product_enrollment", uniqueConstraints = {
        @UniqueConstraint(name = "uc_serviceproductenrollment", columnNames = {"schedule_id", "cycle_subspan_id", "party_id"})
})
@NamedQuery(
        name = ServiceProductEnrollment.FIND_BY_SCHEDULE_ID_AND_USER_PARTY_ROLE_ID,
        query = "select spe from ServiceProductEnrollment spe " +
                "join Schedule s on s = spe.schedule " +
                "join UserRole upr on upr = spe.userRole " +
                "where s.id = :scheduleId " +
                "and upr.id = :userPartyRoleId"
)
@NamedEntityGraphs(
        @NamedEntityGraph(
                name = ServiceProductEnrollment.SCHEDULE_ID_USER_ROLE_ID_CYCLESUBSPAN_ID_SERVICE_PRODUCT_CYCLE_ID,
                attributeNodes = {
                        @NamedAttributeNode(value = "schedule", subgraph = "schedule.subgraph"),
                        @NamedAttributeNode(value = "userRole", subgraph = "userPartyRole.subgraph"),
                        @NamedAttributeNode(value = "serviceProductSeriesEnrollment", subgraph = "serviceProductSeriesEnrollment.subgraph"),
                        @NamedAttributeNode(value = "cycleSubspan", subgraph = "cycleSubspan.subgraph")
                },
                subgraphs = {
                        @NamedSubgraph(
                                name = "schedule.subgraph",
                                attributeNodes = {
                                        @NamedAttributeNode(value = "id")
                                }
                        ),
                        @NamedSubgraph(
                                name = "userPartyRole.subgraph",
                                attributeNodes = {
                                        @NamedAttributeNode(value = "id")
                                }
                        ),
                        @NamedSubgraph(
                                name = "serviceProductSeriesEnrollment.subgraph",
                                attributeNodes = {
                                        @NamedAttributeNode(value = "id"),
                                        @NamedAttributeNode(value = "serviceProductSeries", subgraph = "serviceProductSeries.subgraph")
                                }
                        ),
                        @NamedSubgraph(
                                name = "serviceProductSeries.subgraph",
                                attributeNodes = {
                                        @NamedAttributeNode(value = "id"),
                                }
                        ),
                        @NamedSubgraph(
                                name = "cycleSubspan.subgraph",
                                attributeNodes = {
                                        @NamedAttributeNode(value = "id")
                                }
                        )
                }
        )
)
public class ServiceProductEnrollment {
    public static final String FIND_BY_SCHEDULE_ID_AND_USER_PARTY_ROLE_ID = "ServiceProductEnrollment.findByScheduleIdAndUserPartyRoleId";
    public static final String SCHEDULE_ID_USER_ROLE_ID_CYCLESUBSPAN_ID_SERVICE_PRODUCT_CYCLE_ID = "ServiceProductEnrollment.graph";
    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "service_product_cycle_enrollment_id", nullable = false)
    private ServiceProductSeriesEnrollment serviceProductSeriesEnrollment;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserRole userRole;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    public ServiceProductSeriesEnrollment getServiceProductCycleEnrollment() {
        return serviceProductSeriesEnrollment;
    }

    public void setServiceProductSeriesEnrollment(ServiceProductSeriesEnrollment serviceProductSeriesEnrollment) {
        this.serviceProductSeriesEnrollment = serviceProductSeriesEnrollment;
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
        if (!(o instanceof ServiceProductEnrollment that)) return false;
        return Objects.equals(schedule, that.getSchedule()) && Objects.equals(serviceProductSeriesEnrollment, that.getServiceProductCycleEnrollment()) && Objects.equals(cycleSubspan, that.getCycleSubspan()) && Objects.equals(userRole, that.getUserPartyRole());
    }

    @Override
    public int hashCode() {
        return Objects.hash(schedule, serviceProductSeriesEnrollment, cycleSubspan, userRole);
    }

    public ServiceProductEnrollment(ServiceProductSeriesEnrollment serviceProductSeriesEnrollment, UserRole userRole, CycleSubspan cycleSubspan, Schedule schedule) {
        setServiceProductSeriesEnrollment(serviceProductSeriesEnrollment);
        setUserPartyRole(userRole);
        setCycleSubspan(cycleSubspan);
        setSchedule(schedule);
    }

    /**
     * Hibernate ONLY.
     * */
    protected ServiceProductEnrollment() {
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

}
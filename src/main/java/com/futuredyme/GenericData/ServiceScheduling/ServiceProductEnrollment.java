package com.futuredyme.GenericData.ServiceScheduling;

import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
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
                "join UserPartyRole upr on upr = spe.userPartyRole " +
                "where s.id = :scheduleId " +
                "and upr.id = :userPartyRoleId"
)
@NamedEntityGraphs(
        @NamedEntityGraph(
                name = ServiceProductEnrollment.SCHEDULE_ID_USER_ROLE_ID_CYCLESUBSPAN_ID_SERVICE_PRODUCT_CYCLE_ID,
                attributeNodes = {
                        @NamedAttributeNode(value = "schedule", subgraph = "schedule.subgraph"),
                        @NamedAttributeNode(value = "userPartyRole", subgraph = "userPartyRole.subgraph"),
                        @NamedAttributeNode(value = "serviceProductSeriesEnrollment", subgraph = "serviceProductCycleEnrollment.subgraph"),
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
                                name = "serviceProductCycleEnrollment.subgraph",
                                attributeNodes = {
                                        @NamedAttributeNode(value = "id"),
                                        @NamedAttributeNode(value = "serviceProductCycle", subgraph = "serviceProductCycle.subgraph")
                                }
                        ),
                        @NamedSubgraph(
                                name = "serviceProductCycle.subgraph",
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
    private UserPartyRole userPartyRole;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    public ServiceProductSeriesEnrollment getServiceProductCycleEnrollment() {
        return serviceProductSeriesEnrollment;
    }

    public void setServiceProductCycleEnrollment(ServiceProductSeriesEnrollment serviceProductSeriesEnrollment) {
        this.serviceProductSeriesEnrollment = serviceProductSeriesEnrollment;
        this.setSchedule(serviceProductSeriesEnrollment.getServiceProductCycle().getSchedule());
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
        return Objects.equals(schedule, that.getSchedule()) && Objects.equals(serviceProductSeriesEnrollment, that.getServiceProductCycleEnrollment()) && Objects.equals(cycleSubspan, that.getCycleSubspan()) && Objects.equals(userPartyRole, that.getUserPartyRole());
    }

    @Override
    public int hashCode() {
        return Objects.hash(schedule, serviceProductSeriesEnrollment, cycleSubspan, userPartyRole);
    }

    public ServiceProductEnrollment() {
    }

    public ServiceProductEnrollment(ServiceProductSeriesEnrollment serviceProductSeriesEnrollment, UserPartyRole userPartyRole, CycleSubspan cycleSubspan) {
        setServiceProductCycleEnrollment(serviceProductSeriesEnrollment);
        setUserPartyRole(userPartyRole);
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

    public UserPartyRole getUserPartyRole() {
        return userPartyRole;
    }

    protected void setUserPartyRole(UserPartyRole userPartyRole) {
        this.userPartyRole = userPartyRole;
        setParty(userPartyRole.getPartyAssignedToRole());
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

}
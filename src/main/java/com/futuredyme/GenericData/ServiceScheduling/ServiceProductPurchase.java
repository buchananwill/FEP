package com.futuredyme.GenericData.ServiceScheduling;

import com.futuredyme.GenericData.Calendar.Schedule;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;
import jakarta.persistence.*;

import java.util.Objects;



@NamedQuery(
        name = ServiceProductPurchase.FIND_BY_SCHEDULE_ID_AND_USER_PARTY_ROLE_ID,
        query = "select spp from ServiceProductPurchase spp " +
                "join Schedule s on s = spp.schedule " +
                "join UserRole upr on upr = spp.userRole " +
                "where s.id = :scheduleId " +
                "and upr.id = :userPartyRoleId"
)
@NamedEntityGraphs(
        @NamedEntityGraph(
                name = ServiceProductPurchase.SCHEDULE_ID_USER_ROLE_ID_CYCLESUBSPAN_ID_SERVICE_PRODUCT_CYCLE_ID,
                attributeNodes = {
                        @NamedAttributeNode(value = "schedule", subgraph = "schedule.subgraph"),
                        @NamedAttributeNode(value = "userRole", subgraph = "userPartyRole.subgraph"),
                        @NamedAttributeNode(value = "serviceProductSeriesPurchase", subgraph = "serviceProductSeriesPurchase.subgraph"),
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
                                name = "serviceProductSeriesPurchase.subgraph",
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
@Entity
@Table(name = "service_product_purchase", uniqueConstraints = {
        @UniqueConstraint(name = "uc_serviceproductpurchase", columnNames = {"schedule_id", "service_product_cycle_purchase_id", "cycle_subspan_id"})
})
public class ServiceProductPurchase {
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
    @JoinColumn(name = "service_product_cycle_purchase_id", nullable = false)
    private ServiceProductSeriesPurchase serviceProductSeriesPurchase;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;

    @ManyToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "user_party_role_id", nullable = false)
    private UserRole userRole;

    public ServiceProductSeriesPurchase getServiceProductCyclePurchase() {
        return serviceProductSeriesPurchase;
    }

    public void setServiceProductCyclePurchase(ServiceProductSeriesPurchase serviceProductSeriesPurchase) {
        this.serviceProductSeriesPurchase = serviceProductSeriesPurchase;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductPurchase that)) return false;
        return Objects.equals(schedule, that.getSchedule())
                && Objects.equals(serviceProductSeriesPurchase, that.getServiceProductCyclePurchase())
                && Objects.equals(cycleSubspan, that.getCycleSubspan());
    }

    @Override
    public int hashCode() {
        return Objects.hash(schedule, serviceProductSeriesPurchase, cycleSubspan);
    }

    public ServiceProductPurchase() {
    }

    public ServiceProductPurchase(ServiceProductSeriesPurchase serviceProductSeriesEnrollment, UserRole userRole, CycleSubspan cycleSubspan) {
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
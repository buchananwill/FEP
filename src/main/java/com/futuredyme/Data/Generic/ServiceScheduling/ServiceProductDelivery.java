package com.futuredyme.Data.Generic.ServiceScheduling;


import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import jakarta.persistence.*;

import java.util.Objects;
@NamedEntityGraph(
        name = ServiceProductDelivery.SERVICE_PRODUCT_DELIVERY_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "schedule", subgraph = "schedule.subgraph"),
                @NamedAttributeNode(value = "cycleSubspan", subgraph = "cycleSubspan.subgraph"),
                @NamedAttributeNode(value = "providerPartyRole", subgraph = "providerPartyRole.subgraph"),
                @NamedAttributeNode(value = "serviceProduct", subgraph = "serviceProduct.subgraph"),
                @NamedAttributeNode(value = "party", subgraph = "party.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "schedule.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "cycleSubspan.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                        }
                ),
                @NamedSubgraph(
                        name = "providerPartyRole.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "partyAssignedToRole.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceProduct.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("id"),
                                @NamedAttributeNode(value = "serviceProductCycle", subgraph = "serviceProductCycle.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "party.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("id")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceProductCycle.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("id")
                        }
                )
        }
)
@Entity
@Table(name = "ServiceProductDelivery", uniqueConstraints = {
        @UniqueConstraint(name = "uc_serviceproductdelivery", columnNames = {"schedule_id", "cycle_subspan_id", "party_id"})
})
public class ServiceProductDelivery {
    public static final String SERVICE_PRODUCT_DELIVERY_GRAPH = "ServiceProductDelivery.graph";
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private Schedule schedule;

    @ManyToOne
    private ServiceProduct serviceProduct;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_party_role_id")
    private ProviderPartyRole providerPartyRole;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    public ServiceProductDelivery() {
    }

    public ServiceProductDelivery(ServiceProduct serviceProduct, CycleSubspan cycleSubspan) {
        this.serviceProduct = serviceProduct;
        this.cycleSubspan = cycleSubspan;
        this.providerPartyRole = serviceProduct.getProviderPartyRole();
        setSchedule(serviceProduct.getScheduleVersion());
        setParty(serviceProduct.getProviderParty());
    }

    @Override
    public int hashCode() {
        return Objects.hash(schedule, serviceProduct, cycleSubspan, providerPartyRole);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductDelivery that)) return false;
        return Objects.equals(schedule, that.getSchedule()) && Objects.equals(serviceProduct, that.getServiceProduct()) && Objects.equals(cycleSubspan, that.getCycleSubspan()) && Objects.equals(providerPartyRole, that.getProviderPartyRole());
    }

    public Schedule getSchedule() {
        return schedule;
    }

    protected void setSchedule(Schedule schedule) {
        if (this.schedule != null) {
            this.schedule.getServiceProductDeliveries().remove(this);
        }
        this.schedule = schedule;
    }

    public Party getParty() {
        return party;
    }

    protected void setParty(Party party) {
        this.party = party;
    }

    public ProviderPartyRole getProviderPartyRole() {
        return providerPartyRole;
    }

    protected void setProviderPartyRole(ProviderPartyRole providerPartyRole) {
        this.providerPartyRole = providerPartyRole;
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

    public ServiceProduct getServiceProduct() {
        return serviceProduct;
    }

    protected void setServiceProduct(ServiceProduct serviceProduct) {
        this.serviceProduct = serviceProduct;
    }

    /**
     * USED WHEN CHANGING THE PROVIDER ASSIGNED TO A PRODUCT.
     * CALLED WITHIN THE SERVICE PRODUCT OBJECT SO CANNOT MODIFY BACK IN THAT DIRECTION.
     * */
    public void setToNull() {
        this.serviceProduct = null;
        if (this.schedule != null)
            this.schedule.getServiceProductDeliveries().remove(this);
        this.schedule = null;
    }
}

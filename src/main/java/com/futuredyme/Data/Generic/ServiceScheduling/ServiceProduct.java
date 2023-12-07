package com.futuredyme.Data.Generic.ServiceScheduling;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

@NamedEntityGraph(
        name = ServiceProduct.SERVICE_PRODUCT_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "serviceProductCycle", subgraph = "serviceProductCycle.subgraph"),
                @NamedAttributeNode(value = "providerPartyRole", subgraph = "providerPartyRole.subgraph"),
                @NamedAttributeNode(value = "providerParty", subgraph = "providerParty.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceProductCycle.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "serviceProductCycleSchema", subgraph = "serviceProductCycleSchema.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "providerPartyRole.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "providerParty.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceProductCycleSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                )
        }
)

@Entity
@Table(
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {
                                "service_product_cycle_id",
                                "cycle_subspan_group_id",
                                "schedule_version_id"
                        }
                )
        }
)
public class ServiceProduct implements Comparable<ServiceProduct> {

    public static final String SERVICE_PRODUCT_GRAPH = "ServiceProduct.graph";
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_party_id")
    Party providerParty;
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_version_id", nullable = false)
    private Schedule schedule;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "service_product_cycle_id"
    )
    private ServiceProductCycle serviceProductCycle;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_group_id")
    private CycleSubspanGroup cycleSubSpanGroup;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_party_role_id")
    private ProviderPartyRole providerPartyRole;
    @OneToMany(mappedBy = "serviceProduct", cascade = {CascadeType.ALL})
    private List<ServiceProductDelivery> serviceProductDeliveries = new ArrayList<>();
    protected ServiceProduct() {
    }
    public ServiceProduct(CycleSubspanGroup cycleSubSpanGroup, ProviderPartyRole providerPartyRole, ServiceProductCycle serviceProductCycle) {
        this.serviceProductCycle = serviceProductCycle;
        this.providerPartyRole = providerPartyRole;
        this.providerParty = providerPartyRole.getPartyAssignedToRole();
        this.cycleSubSpanGroup = cycleSubSpanGroup;
    }

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    public Schedule getSchedule() {
        return schedule;
    }

    public void setSchedule(Schedule schedule) {
        this.schedule = schedule;
        generateDeliveries();
    }

    public CycleSubspanGroup getCycleSubSpanGroup() {
        return cycleSubSpanGroup;
    }

    /**
     * The Java runtime identity of a ServiceProduct is derived from its CycleSubspanGroup. This must only be changed in a single database round-trip transaction.
     * */
    public void setCycleSubSpanGroup(CycleSubspanGroup cycleSubSpanGroup) {
        if (!this.serviceProductDeliveries.isEmpty()) throw new IllegalStateException("Service Product Deliveries must be cleared before changing Provider Party.");
        this.cycleSubSpanGroup = cycleSubSpanGroup;

    }

    public Party getProviderParty() {
        return providerParty;
    }

    protected void setProviderParty(Party providerParty) {
        this.providerParty = providerParty;
    }

    public ProviderPartyRole getProviderPartyRole() {
        return providerPartyRole;
    }

    public void setProviderPartyRole(ProviderPartyRole providerPartyRole) {
        if (!this.serviceProductDeliveries.isEmpty()) throw new IllegalStateException("Service Product Deliveries must be cleared before changing Provider Party.");
        this.providerPartyRole = providerPartyRole;
        setProviderParty(providerPartyRole.getPartyAssignedToRole());
       generateDeliveries();
    }

    /**
     * Deliveries must be cleared first.
     */

    public List<ServiceProductDelivery> generateDeliveries() {
        if (this.providerPartyRole == null || this.cycleSubSpanGroup == null || this.schedule == null || !serviceProductDeliveries.isEmpty()) throw new IllegalStateException("Must have schedule version to generate deliveries.");
        cycleSubSpanGroup.getCycleSubSpans()
                .stream()
                .map(cycleSubspan -> new ServiceProductDelivery(this, cycleSubspan))
                .forEach(serviceProductDeliveries::add);
        return new ArrayList<>(serviceProductDeliveries);
    }

    public Set<ServiceProductDelivery> clearDeliveries() {
        HashSet<ServiceProductDelivery> staleDeliveries = new HashSet<>();
        if (!serviceProductDeliveries.isEmpty()) {
            staleDeliveries.addAll(serviceProductDeliveries);
            serviceProductDeliveries.clear();
        }
        return staleDeliveries;
    }

    @Override
    public int compareTo(@NotNull ServiceProduct o) {
        return cycleSubSpanGroup.compareTo(o.getCycleSubspanGroup());
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubSpanGroup;
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubSpanGroup, serviceProductCycle);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProduct that)) return false;
        return cycleSubSpanGroup.equals(that.getCycleSubspanGroup()) && serviceProductCycle.equals(that.getServiceProductCycle());
    }

    public ServiceProductCycle getServiceProductCycle() {
        return serviceProductCycle;
    }

    protected void setServiceProductCycle(ServiceProductCycle serviceProductCycle) {
        this.serviceProductCycle = serviceProductCycle;
        setSchedule(serviceProductCycle.getSchedule());
    }

    public List<ServiceProductDelivery> getServiceProductDeliveries() {
        return serviceProductDeliveries;
    }

    protected void setServiceProductDeliveries(List<ServiceProductDelivery> serviceProductDeliveries) {
        this.serviceProductDeliveries = serviceProductDeliveries;
    }

    @PrePersist
    private void validateAttributes() {
        if (!getScheduleVersion().equals(getServiceProductCycle().getSchedule())) throw new IllegalStateException("Schedule version must match across ServiceProduct and ServiceProductCycle");
        if (!this.providerParty.equals(this.providerPartyRole.getPartyAssignedToRole())) throw new IllegalStateException("Provider Role must match Party Id assigned to that role.");
    }

    public Schedule getScheduleVersion() {
        return schedule;
    }

    public void setScheduleVersion(Schedule schedule) {
        this.schedule = schedule;

    }

    public Set<CycleSubspan> getCycleSubspans() {
        if (!serviceProductDeliveries.isEmpty()) return serviceProductDeliveries.stream().map(ServiceProductDelivery::getCycleSubspan).collect(Collectors.toCollection(TreeSet::new));
        else return cycleSubSpanGroup.getCycleSubSpans();
    }
}

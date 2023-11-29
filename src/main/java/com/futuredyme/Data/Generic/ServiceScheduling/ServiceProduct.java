package com.futuredyme.Data.Generic.ServiceScheduling;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;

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

    @ManyToOne
    @JoinColumn(name = "provider_party_id")
    Party providerParty;
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "schedule_version_id", nullable = false)
    private Schedule schedule;
    @ManyToOne
    @JoinColumn(
            name = "service_product_cycle_id"
    )
    private ServiceProductCycle serviceProductCycle;
    @ManyToOne
    @JoinColumn(name = "cycle_subspan_group_id")
    private CycleSubspanGroup cycleSubSpanGroup;
    @ManyToOne
    @JoinColumn(name = "provider_party_role_id")
    private ProviderPartyRole providerPartyRole;
    @OneToMany(mappedBy = "serviceProduct", cascade = {CascadeType.ALL})
    private List<ServiceProductDelivery> serviceProductDeliveries = new ArrayList<>();

    protected ServiceProduct() {
    }

    public ServiceProduct(CycleSubspanGroup cycleSubSpanGroup, ProviderPartyRole providerPartyRole, ServiceProductCycle serviceProductCycle) {
        setServiceProductCycle(serviceProductCycle);
        this.cycleSubSpanGroup = cycleSubSpanGroup;
        this.providerPartyRole = providerPartyRole;
        this.providerParty = providerPartyRole.getPartyAssignedToRole();
        updateDeliveries();
    }

    protected void setScheduleVersion(Schedule schedule) {
        this.schedule = schedule;
        serviceProductDeliveries.forEach(serviceProductDelivery -> {
            serviceProductDelivery.setSchedule(schedule);
        });

    }

    public CycleSubspanGroup getCycleSubSpanGroup() {
        return cycleSubSpanGroup;
    }

    public Party getProviderParty() {
        return providerParty;
    }

    protected void setProviderParty(Party providerParty) {
        this.providerParty = providerParty;
    }

    public Schedule getScheduleVersion() {
        return schedule;
    }

    /**
     * The Java runtime identity of a ServiceProduct is derived from its CycleSubspanGroup. This must only be changed in a single database round-trip transaction.
     * */
    public void setCycleSubSpanGroup(CycleSubspanGroup cycleSubSpanGroup) {
        this.cycleSubSpanGroup = cycleSubSpanGroup;
        updateDeliveries();
    }

    private void updateDeliveries() {
        clearDeliveries();
        cycleSubSpanGroup.getCycleSubSpans()
                .stream()
                .map(cycleSubspan -> new ServiceProductDelivery(this, cycleSubspan))
                .forEach(serviceProductDeliveries::add);
    }

    public ProviderPartyRole getProviderPartyRole() {
        return providerPartyRole;
    }

    public void setProviderPartyRole(ProviderPartyRole providerPartyRole) {
        this.providerPartyRole = providerPartyRole;
        setProviderParty(providerPartyRole.getPartyAssignedToRole());
        updateDeliveries();
    }

    private void clearDeliveries() {
        if (!serviceProductDeliveries.isEmpty()) {
            serviceProductDeliveries.forEach(ServiceProductDelivery::setToNull);
            serviceProductDeliveries.clear();
        }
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
        setScheduleVersion(serviceProductCycle.getScheduleVersion());
    }

    public List<ServiceProductDelivery> getServiceProductDeliveries() {
        return serviceProductDeliveries;
    }

    protected void setServiceProductDeliveries(List<ServiceProductDelivery> serviceProductDeliveries) {
        this.serviceProductDeliveries = serviceProductDeliveries;
    }

    @PrePersist
    private void validateAttributes() {
        if (!getScheduleVersion().equals(getServiceProductCycle().getScheduleVersion())) throw new IllegalStateException("Schedule version must match across ServiceProduct and ServiceProductCycle");
        if (!this.providerParty.equals(this.providerPartyRole.getPartyAssignedToRole())) throw new IllegalStateException("Provider Role must match Party Id assigned to that role.");
    }
}

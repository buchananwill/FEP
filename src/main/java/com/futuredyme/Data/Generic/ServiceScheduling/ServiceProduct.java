package com.futuredyme.Data.Generic.ServiceScheduling;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {
                                "service_product_cycle_id",
                                "cycle_subspan_group_id",
                                "schedule_version_id"
                        }
                ),
                @UniqueConstraint(
                        columnNames = {
                                "cycle_subspan_group_id",
                                "provider_party_id",
                                "schedule_version_id"
                        }
                )
        }
)
public class ServiceProduct implements Comparable<ServiceProduct> {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "schedule_version_id", nullable = false)
    private Schedule scheduleVersion;

    @ManyToOne
    @JoinColumn(
            name = "service_product_cycle_id"
    )
    ServiceProductCycle serviceProductCycle;

    @ManyToOne
            @JoinColumn(name = "cycle_subspan_group_id")
    CycleSubspanGroup cycleSubSpanGroup;

    @ManyToOne
    @JoinColumn(name = "provider_party_role_id")
    ProviderPartyRole providerPartyRole;

    public Party getProviderParty() {
        return providerParty;
    }

    private void setProviderParty(Party providerParty) {
        this.providerParty = providerParty;
    }

    @ManyToOne
    @JoinColumn(name = "provider_party_id")
    Party providerParty;


    public Schedule getScheduleVersion() {
        return scheduleVersion;
    }

    public void setScheduleVersion(Schedule scheduleVersion) {
        this.scheduleVersion = scheduleVersion;
    }

    public void setProviderPartyRole(ProviderPartyRole providerPartyRole) {
        this.providerPartyRole = providerPartyRole;
        setProviderParty(providerPartyRole.getPartyAssignedToRole());
    }

    public ServiceProduct() {
    }

    public ServiceProduct(CycleSubspanGroup cycleSubSpanGroup, ProviderPartyRole providerPartyRole) {
        this.cycleSubSpanGroup = cycleSubSpanGroup;
        setProviderPartyRole(providerPartyRole);
    }

    public ServiceProductCycle getServiceProductCycle() {
        return serviceProductCycle;
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubSpanGroup;
    }

    public ProviderPartyRole getProviderPartyRole() {
        return providerPartyRole;
    }

    @Override
    public int compareTo(@NotNull ServiceProduct o) {
        return cycleSubSpanGroup.compareTo(o.getCycleSubspanGroup());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProduct that)) return false;
        return cycleSubSpanGroup.equals(that.getCycleSubspanGroup()) && serviceProductCycle.equals(that.getServiceProductCycle());
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubSpanGroup, serviceProductCycle);
    }
}

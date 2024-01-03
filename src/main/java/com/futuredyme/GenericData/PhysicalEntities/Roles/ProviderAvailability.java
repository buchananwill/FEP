package com.futuredyme.GenericData.PhysicalEntities.Roles;

import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import jakarta.persistence.*;

@Entity
public class ProviderAvailability {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_party_role_id", nullable = false)
    private ProviderPartyRole providerPartyRole;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;

    /**
     * Hibernate ONLY
     * */
    protected ProviderAvailability() {
    }

    public ProviderAvailability(ProviderPartyRole providerPartyRole, CycleSubspan cycleSubspan) {
        this.providerPartyRole = providerPartyRole;
        this.cycleSubspan = cycleSubspan;
    }

    public Long getId() {
        return id;
    }

    public ProviderPartyRole getProviderPartyRole() {
        return providerPartyRole;
    }

    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }

    public static class Factory {
        private final ProviderPartyRole providerPartyRole;

        public Factory(ProviderPartyRole providerPartyRole) {
            this.providerPartyRole = providerPartyRole;
        }

        public ProviderAvailability create(CycleSubspan cycleSubspan) {
            return new ProviderAvailability(providerPartyRole, cycleSubspan);
        }


    }

}

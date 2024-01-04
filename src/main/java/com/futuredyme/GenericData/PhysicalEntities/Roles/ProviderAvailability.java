package com.futuredyme.GenericData.PhysicalEntities.Roles;

import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import jakarta.persistence.*;

@Entity
@Table(name = "provider_availability")
public class ProviderAvailability {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_party_role_id", nullable = false)
    private ProviderRole providerRole;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;

    /**
     * Hibernate ONLY
     * */
    protected ProviderAvailability() {
    }

    public ProviderAvailability(ProviderRole providerRole, CycleSubspan cycleSubspan) {
        this.providerRole = providerRole;
        this.cycleSubspan = cycleSubspan;
    }

    public Long getId() {
        return id;
    }

    public ProviderRole getProviderPartyRole() {
        return providerRole;
    }

    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }

    public static class Factory {
        private final ProviderRole providerRole;

        public Factory(ProviderRole providerRole) {
            this.providerRole = providerRole;
        }

        public ProviderAvailability create(CycleSubspan cycleSubspan) {
            return new ProviderAvailability(providerRole, cycleSubspan);
        }


    }

}

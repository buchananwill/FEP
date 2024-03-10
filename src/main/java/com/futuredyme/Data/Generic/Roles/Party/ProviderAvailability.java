package com.futuredyme.Data.Generic.Roles.Party;

import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Roles.AvailabilityCode;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import jakarta.persistence.*;

@Entity
@Table(name = "provider_availability", uniqueConstraints = {
        @UniqueConstraint(name = "uc_provideravailability", columnNames = {"party_id", "cycle_subspan_id"})
})
public class ProviderAvailability {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_party_role_id", nullable = false)
    private ProviderRole providerRole;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;
    @Enumerated(EnumType.ORDINAL)
    private AvailabilityCode availabilityCode;

    /**
     * Hibernate ONLY
     * */
    protected ProviderAvailability() {
    }

    public ProviderAvailability(ProviderRole providerRole, CycleSubspan cycleSubspan, AvailabilityCode availabilityCode) {
        this.providerRole = providerRole;
        this.cycleSubspan = cycleSubspan;
        this.availabilityCode = availabilityCode;
        this.party = providerRole.getParty();
    }

    public AvailabilityCode getAvailabilityCode() {
        return availabilityCode;
    }

    public boolean setAvailabilityCode(AvailabilityCode availabilityCode) {

        if (this.availabilityCode != availabilityCode) {
            this.availabilityCode = availabilityCode;
            return true;
        }
        return false;
    }

    public Party getParty() {
        return party;
    }

    public void setParty(Party party) {
        this.party = party;
    }

    public Long getId() {
        return id;
    }

    public ProviderRole getProviderRole() {
        return providerRole;
    }

    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }

}

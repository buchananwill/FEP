package com.futuredyme.Entities.Roles.Party;

import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Dto.Generic.Secondary.ProviderRoleAvailabilityDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "role_availability", uniqueConstraints = {
        @UniqueConstraint(name = "uc_provider_availability", columnNames = {"party_id", "cycle_subspan_id"})
})
@Audited
public class ProviderRoleAvailability implements
        IntersectionEntityRead<ProviderRole, CycleSubspan>,
        SelfSerializing<ProviderRoleAvailability, ProviderRoleAvailabilityDto, Long>,
        LongIdentifiable, IdSettable<Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_party_role_id", nullable = false)
    private ProviderRole providerRole;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "party_id", nullable = false)
    private Party party;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;
    @Enumerated(EnumType.ORDINAL)
    private AvailabilityCode availabilityCode;

    /**
     * Hibernate ONLY
     * */
    protected ProviderRoleAvailability() {
    }

    public ProviderRoleAvailability(ProviderRole providerRole, CycleSubspan cycleSubspan, AvailabilityCode availabilityCode) {
        this.providerRole = providerRole;
        this.cycleSubspan = cycleSubspan;
        this.availabilityCode = availabilityCode;
        this.party = providerRole.getParty();
        this.party.getProviderAvailabilities().add(this);
        this.providerRole.getProviderAvailabilities().add(this);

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

    @Override
    public ProviderRole getEntityA() {
        return getProviderRole();
    }

    @Override
    public CycleSubspan getEntityB() {
        return getCycleSubspan();
    }

    @Override
    public ProviderRoleAvailabilityDto convertToDto() {
        return ProviderRoleAvailabilityDto.extract(this);
    }

    @Override
    public void setId(Long idValue) {
        this.id = idValue;
    }
}

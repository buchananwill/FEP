package com.futuredyme.Entities.Roles.Party.Provider;

import com.azure.core.annotation.Get;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleAvailabilityDto;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.envers.Audited;

import java.util.function.Predicate;

@Entity
@Table(name = "provider_role_availability", uniqueConstraints = {
        @UniqueConstraint(name = "uc_provider_role_availability", columnNames = {"party_id", "cycle_subspan_id"})
})
@Audited
public class ProviderRoleAvailability implements
        SelfSerializing<ProviderRoleAvailability, ProviderRoleAvailabilityDto, Long>,
        LongIdentifiable, IdSettable<Long>, RoleAvailability<ProviderRole>, IntersectionEntityRead<ProviderRole, CycleSubspan>  {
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
    @Getter
    private CycleSubspan cycleSubspan;
    @Enumerated(EnumType.ORDINAL)
    private AvailabilityCode availabilityCode;

    /**
     * Hibernate ONLY
     * */
    protected ProviderRoleAvailability() {
    }

    public static Predicate<ProviderRoleAvailability> getProviderRoleTypePredicate(ProviderRoleType providerRoleType) {
        return (providerRoleAvailability -> providerRoleAvailability.getProviderRole().getType().equals(providerRoleType));
    }

    public ProviderRoleAvailability(ProviderRole providerRole, CycleSubspan cycleSubspan, AvailabilityCode availabilityCode) {
        this.providerRole = providerRole;
        this.cycleSubspan = cycleSubspan;
        this.availabilityCode = availabilityCode;
        this.party = providerRole.getParty();
        this.party.getProviderRoleAvailabilities().add(this);
        this.providerRole.getProviderAvailabilities().add(this);

    }

    @Override
    public AvailabilityCode getAvailabilityCode() {
        return availabilityCode;
    }

    @Override
    public boolean setAvailabilityCode(AvailabilityCode availabilityCode) {

        if (this.availabilityCode != availabilityCode) {
            this.availabilityCode = availabilityCode;
            return true;
        }
        return false;
    }

    @Override
    public boolean isAvailable() {
        return availabilityCode.equals(AvailabilityCode.TRUE);
    }

    @Override
    public Long getRoleTypeId() {
        return getProviderRole().getRoleType().getId();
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

    public Long getCycleSubspanId() {
        return cycleSubspan.getId();
    }

    @Override
    public Long getBaseEntityId() {
        return party.getId();
    }


    public ProviderRole getEntityA() {
        return getProviderRole();
    }


    public CycleSubspan getEntityB() {
        return cycleSubspan;
    }

    @Override
    public ProviderRoleAvailabilityDto convertToDto() {
        return ProviderRoleAvailabilityDto.extract(this);
    }

    @Override
    public void setId(Long idValue) {
        this.id = idValue;
    }

    public boolean isNeverAvailable() {
        return getAvailabilityCode().equals(AvailabilityCode.NEVER);
    }
}

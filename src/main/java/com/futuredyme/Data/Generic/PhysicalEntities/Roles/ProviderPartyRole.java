package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;

@Entity
public class ProviderPartyRole extends ServicePartyRole {

    @JoinColumn(
            name = "provider_party_role"
    )
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private ServiceRoleType providerRoleType;

    @OneToMany(mappedBy = "fromPartyRole")
    private Collection<PartyRoleRelationship> partyRoleRelationship = new HashSet<>();

    public ProviderPartyRole(ServiceRoleType serviceRoleType) {
        this.setServiceRoleType(serviceRoleType);
    }

    public ProviderPartyRole() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServicePartyRole that)) return false;
        return Objects.equals(id, that.getId());
    }




    @Override
    public ProviderPartyRole setName(String name) {
        this.name = name;
        return this;
    }

    @Override
    public Party getPartyAssignedToRole() {
        return partyAssignedToRole;
    }

    @Override
    public ProviderPartyRole setPartyAssignedToRole(Party partyProposedForRole) {
        if (getServiceRoleType().checkPartyCanPerformRole(partyProposedForRole)) {
            if (this.name == null)
                setName(this.providerRoleType.toString() + " " + partyProposedForRole.getId().toString());
            this.partyAssignedToRole = partyProposedForRole;
        } else
            throw new IllegalArgumentException("Party " + partyProposedForRole + " not suitable for role of type " + getServiceRoleType());
        return this;
    }


    public ServiceRoleType getServiceRoleType() {
        if (providerRoleType ==null)
            throw new IllegalStateException("Type must be assigned to properly initialise role");
        return providerRoleType;
    }

    @Override
    public ProviderPartyRole setServiceRoleType(ServiceRoleType genericPartyRoleType) {
        this.providerRoleType = genericPartyRoleType;
        return this;
    }

    public Collection<PartyRoleRelationship> getPartyRoleRelationships() {
        return partyRoleRelationship;
    }

    public void setPartyRoleRelationship(Collection<PartyRoleRelationship> partyRoleRelationship) {
        this.partyRoleRelationship = partyRoleRelationship;
    }
}

package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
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
    private ServiceProductType providerRoleType;

    @OneToMany(mappedBy = "fromPartyRole")
    private Collection<PartyRoleRelationship> partyRoleRelationship = new HashSet<>();

    public ProviderPartyRole(ServiceProductType serviceProductType, Party partyAssignedToRole) {
        this.setServiceProductType(serviceProductType);
        setPartyAssignedToRole(partyAssignedToRole);
        setStartDate(LocalDateTime.now());
        providerRoleType.getProviderPartyRoles().add(this);
    }

    protected ProviderPartyRole() {
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProviderPartyRole that)) return false;
        return Objects.equals(providerRoleType, that.getServiceProductType()) && Objects.equals(getPartyAssignedToRole(), that.getPartyAssignedToRole()) && Objects.equals(getStartDate(), that.getStartDate());
    }

    @Override
    public int hashCode() {
        return Objects.hash(providerRoleType, getPartyAssignedToRole(), getStartDate(), this.getClass());
    }

    @Override
    public ProviderPartyRole setName(String name) {
        this.name = name;
        return this;
    }

    @Override
    public ProviderPartyRole setPartyAssignedToRole(Party partyAssignedToRole) {
        super.setPartyAssignedToRole(partyAssignedToRole);
        return this;
    }


    public ServiceProductType getServiceProductType() {
        if (providerRoleType ==null)
            throw new IllegalStateException("Type must be assigned to properly initialise role");
        return providerRoleType;
    }

    @Override
    public ProviderPartyRole setServiceProductType(ServiceProductType serviceProductType) {
        this.providerRoleType = serviceProductType;
        return this;
    }

    public Collection<PartyRoleRelationship> getPartyRoleRelationships() {
        return partyRoleRelationship;
    }

    public void setPartyRoleRelationship(Collection<PartyRoleRelationship> partyRoleRelationship) {
        this.partyRoleRelationship = partyRoleRelationship;
    }
}

package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;

@Entity
public class ProviderPartyRole extends ServicePartyRole {

    public ProviderPartyRole(ServiceRoleType serviceRoleType) {
        this.setPartyRoleType(serviceRoleType);
    }

    public ProviderPartyRole() {
    }


    @Override
    public ProviderPartyRole setRoleName(String roleName) {
                super.setRoleName(roleName);
        return this;
    }

    @Override
    public ProviderPartyRole setPartyAssignedToRole(Party partyProposedForRole) {
                super.setPartyAssignedToRole(partyProposedForRole);
        return this;
    }

    @Override
    public ProviderPartyRole setPartyRoleType(ServiceRoleType genericPartyRoleType) {
                super.setPartyRoleType(genericPartyRoleType);
        return this;
    }


}

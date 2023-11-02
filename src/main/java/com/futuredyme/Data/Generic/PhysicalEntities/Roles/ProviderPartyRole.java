package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;

@Entity
public class ProviderPartyRole extends PartyRole{

    @Override
    public void setStartDate(LocalDateTime startDate) {
        super.setStartDate(startDate);
    }

    @Override
    public void setThruDate(LocalDateTime thruDate) {
        super.setThruDate(thruDate);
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
    public ProviderPartyRole setPartyRoleType(AbstractPartyRoleType genericPartyRoleType) {
                super.setPartyRoleType(genericPartyRoleType);
        return this;
    }
}

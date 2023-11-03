package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import jakarta.persistence.Entity;

@Entity
public class UserPartyRole extends ServicePartyRole {


    @Override
    public UserPartyRole setRoleName(String roleName) {
                super.setRoleName(roleName);
        return this;
    }

    @Override
    public UserPartyRole setPartyAssignedToRole(Party partyProposedForRole) {
                super.setPartyAssignedToRole(partyProposedForRole);
        return this;
    }

    @Override
    public UserPartyRole setPartyRoleType(ServiceRoleType genericPartyRoleType) {
                super.setPartyRoleType(genericPartyRoleType);
        return this;
    }
}

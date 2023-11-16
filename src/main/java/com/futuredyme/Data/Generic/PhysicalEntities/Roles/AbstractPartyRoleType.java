package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import jakarta.persistence.*;

@MappedSuperclass
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class AbstractPartyRoleType {

    public abstract boolean checkPartyCanPerformRole(Party proposedParty);

    public abstract long getRoleInstanceLimit();

    public abstract void setRoleInstanceLimit(long roleInstanceLimit);

    public abstract boolean isPartyGroupCanPerformRole();

    public abstract void setPartyGroupCanPerformRole(boolean partyGroupCanPerformRole);

    public abstract Integer getId();

    public abstract String getName();

    public abstract void setName(String name);

    @Override
    public abstract int hashCode();

    @Override
    public abstract boolean equals(Object o);


    public abstract boolean isPersonCanPerformRole();

    public abstract void setPersonCanPerformRole(boolean personCanPerformRole);
}

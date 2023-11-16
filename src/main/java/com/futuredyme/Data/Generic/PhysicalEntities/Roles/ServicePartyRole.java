package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Class needs Builder or Factory pattern to safeguard PartyRoleType null exception.
 * */

@MappedSuperclass
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class ServicePartyRole {

    public ServicePartyRole() {
    }

    public abstract LocalDateTime getStartDate();

    public abstract void setStartDate(LocalDateTime startDate);

    public abstract LocalDateTime getThruDate();

    public abstract void setThruDate(LocalDateTime thruDate);

    public abstract Integer getId();


    public abstract String getName();

    public abstract ServicePartyRole setName(String name);

    @ManyToOne
    public abstract Party getPartyAssignedToRole();

    public abstract ServicePartyRole setPartyAssignedToRole(Party partyProposedForRole);

    @ManyToOne
    public abstract ServiceRoleType getServiceRoleType();

    public abstract ServicePartyRole setServiceRoleType(ServiceRoleType genericPartyRoleType);

}

package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Class needs Builder or Factory pattern to safeguard PartyRoleType null exception.
 * */

@Entity
@Inheritance(
        strategy = InheritanceType.JOINED
)
public abstract class ServicePartyRole {

    @Id
    @GeneratedValue
    protected Integer id;

    @Basic
    protected String name = "";
    @Basic
    protected LocalDateTime startDate;
    @Basic
    protected LocalDateTime thruDate;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    protected Party partyAssignedToRole;


    public ServicePartyRole() {
    }

    public LocalDateTime getStartDate() {
        return this.startDate;
    }

    public void setStartDate(LocalDateTime startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getThruDate() {
        return this.thruDate;
    }

    public void setThruDate(LocalDateTime thruDate) {
        this.thruDate = thruDate;
    }


    public Integer getId() {
        return id;
    }

    protected void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public ServicePartyRole setName(String name) {
        this.name = name;
        return this;
    }


    public Party getPartyAssignedToRole() {
        return this.partyAssignedToRole;
    }

    public abstract ServicePartyRole setPartyAssignedToRole(Party partyProposedForRole);


    public abstract ServicePartyRole setServiceRoleType(ServiceRoleType genericPartyRoleType);

}

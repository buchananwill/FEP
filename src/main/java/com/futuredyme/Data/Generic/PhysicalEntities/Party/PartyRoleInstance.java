package com.futuredyme.Data.Generic.PhysicalEntities.Party;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.AbstractPartyRoleType;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class PartyRoleInstance {

    @Id
    @GeneratedValue
    private Integer partyRoleId;

    private String roleName = "";

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Party partyAssignedToRole;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    private AbstractPartyRoleType<?> partyRoleType;

    private LocalDateTime startDate;

    private LocalDateTime thruDate;

    public PartyRoleInstance() {
    }

    public Integer getPartyRoleId() {
        return partyRoleId;
    }

    public void setPartyRoleId(Integer partyRoleId) {
        this.partyRoleId = partyRoleId;
    }

    public String getRoleName() {
        return roleName;
    }

    public PartyRoleInstance setRoleName(String roleName) {
        this.roleName = roleName;
        return this;
    }

    public Party getPartyAssignedToRole() {
        return partyAssignedToRole;
    }

    public PartyRoleInstance setPartyAssignedToRole(Party partyProposedForRole) {
        if (getPartyRoleType().checkPartyCanPerformRole(partyProposedForRole)) {
            if (this.roleName == null)
                setRoleName(this.partyRoleType.toString() + " " + partyProposedForRole.getParty_id().toString());
            this.partyAssignedToRole = partyProposedForRole;
        } else
            throw new IllegalArgumentException("Party " + partyProposedForRole + " not suitable for role of type " + getPartyRoleType());
        return this;
    }

    public AbstractPartyRoleType<?> getPartyRoleType() {
        return partyRoleType;
    }

    public PartyRoleInstance setPartyRoleType(AbstractPartyRoleType<?> genericPartyRoleType) {
        this.partyRoleType = genericPartyRoleType;
        return this;
    }

    @Override
    public int hashCode() {
        return Objects.hash(partyRoleId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartyRoleInstance that)) return false;
        return Objects.equals(partyRoleId, that.partyRoleId);
    }
}

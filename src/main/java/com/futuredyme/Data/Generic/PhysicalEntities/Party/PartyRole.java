package com.futuredyme.Data.Generic.PhysicalEntities.Party;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class PartyRole {

    @Id
    @GeneratedValue
    private Integer partyRoleId;

    private String roleName = "";

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Party> declaredParties = new HashSet<>();
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    private PartyRoleType partyRoleType;

    public PartyRole() {
    }

    public PartyRoleType getPartyRoleType() {
        return partyRoleType;
    }

    public void setPartyRoleType(PartyRoleType partyRoleType) {
        this.partyRoleType = partyRoleType;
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

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public Set<Party> getDeclaredParties() {
        return declaredParties;
    }

    public void setDeclaredParties(Set<Party> declaredParties) {
        this.declaredParties = declaredParties;
    }

    @Override
    public int hashCode() {
        return Objects.hash(partyRoleId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartyRole that)) return false;
        return Objects.equals(partyRoleId, that.partyRoleId);
    }
}

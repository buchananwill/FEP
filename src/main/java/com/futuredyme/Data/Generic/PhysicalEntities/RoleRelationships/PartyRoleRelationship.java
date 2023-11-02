package com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships;


import com.futuredyme.Data.Generic.PhysicalEntities.Roles.PartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import jakarta.persistence.*;

import java.util.Objects;
@Entity
public class PartyRoleRelationship {
    @Id
    @GeneratedValue
    @Column(name = "party_role_relationship_id")
    private Long partyRoleRelationshipId;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private PartyRoleRelationshipType partyRoleRelationshipType;

    public PartyRole getFromPartyRole() {
        return fromPartyRole;
    }

    public PartyRoleRelationship setFromPartyRole(ProviderPartyRole fromPartyRole) {
        this.fromPartyRole = fromPartyRole;
        return this;
    }

    public PartyRole getToPartyRole() {
        return toPartyRole;
    }

    public PartyRoleRelationship setToPartyRole(PartyRole toPartyRole) {
        this.toPartyRole = toPartyRole;
        return this;
    }

    @ManyToOne
    private ProviderPartyRole fromPartyRole;
    @ManyToOne
    private PartyRole toPartyRole;

    public PartyRoleRelationship(String name) {
        this.name = name;

    }

    public PartyRoleRelationship(String name, PartyRoleRelationshipType partyRoleRelationshipType) {
        setName(name);
        this.partyRoleRelationshipType = partyRoleRelationshipType;
    }

    public PartyRoleRelationship() {
    }

    public PartyRoleRelationshipType getPartyRoleRelationshipType() {
        return partyRoleRelationshipType;
    }

    public PartyRoleRelationship setPartyRoleRelationshipType(PartyRoleRelationshipType partyRoleRelationshipType) {
        this.partyRoleRelationshipType = partyRoleRelationshipType;
        return this;

    }

    public Long getPartyRoleRelationshipId() {
        return partyRoleRelationshipId;
    }

    public void setPartyRoleRelationshipId(Long subjectId) {
        this.partyRoleRelationshipId = subjectId;
    }

    public String getName() {
        return name;
    }

    public void setName(String subjectName) {
        this.name = subjectName;
    }

    @Override
    public int hashCode() {
        if (partyRoleRelationshipId != null) return Objects.hash(partyRoleRelationshipId);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (PartyRoleRelationship) obj;
        if (partyRoleRelationshipId != null && that.partyRoleRelationshipId != null)
            return partyRoleRelationshipId.equals(that.partyRoleRelationshipId);
        else return Objects.equals(this.name, that.name);
    }

    @Override
    public String toString() {
        return "DirectionalRelationshipInstance{" +
                partyRoleRelationshipType +
                ": '" + name + "'" +
                '}';
    }

}


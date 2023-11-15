package com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships;


import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServicePartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Table(uniqueConstraints={
        @UniqueConstraint(columnNames = {"from_party_role", "to_party_role", "party_role_relationship_type", "name"})
})
@Entity
public class PartyRoleRelationship {
    @Id
    @GeneratedValue
    @Column(name = "party_role_relationship_id")
    private Long partyRoleRelationshipId;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "party_role_relationship_type")
    private PartyRoleRelationshipType partyRoleRelationshipType;
    @ManyToOne
    @JoinColumn(name = "from_party_role")
    private ProviderPartyRole fromPartyRole;
    @ManyToOne
    @JoinColumn(name = "to_party_role")
    private ServicePartyRole toServicePartyRole;

    public LocalDateTime getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDateTime fromDate) {
        this.fromDate = fromDate;
    }

    public LocalDateTime getThruDate() {
        return thruDate;
    }

    public void setThruDate(LocalDateTime thruDate) {
        this.thruDate = thruDate;
    }

    LocalDateTime fromDate;
    LocalDateTime thruDate;

    public PartyRoleRelationship(String name) {
        this.name = name;

    }

    public PartyRoleRelationship(String name, PartyRoleRelationshipType partyRoleRelationshipType) {
        setName(name);
        this.partyRoleRelationshipType = partyRoleRelationshipType;
    }

    public PartyRoleRelationship() {
    }

    public ServicePartyRole getFromPartyRole() {
        return fromPartyRole;
    }

    public PartyRoleRelationship setFromPartyRole(ProviderPartyRole fromPartyRole) {
        this.fromPartyRole = fromPartyRole;
        return this;
    }

    public ServicePartyRole getToPartyRole() {
        return toServicePartyRole;
    }

    public PartyRoleRelationship setToPartyRole(ServicePartyRole toServicePartyRole) {
        this.toServicePartyRole = toServicePartyRole;
        return this;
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
        if (partyRoleRelationshipId != null && that.getPartyRoleRelationshipId() != null)
            return partyRoleRelationshipId.equals(that.getPartyRoleRelationshipId());
        else return Objects.equals(this.name, that.getName());
    }

    @Override
    public String toString() {
        return "DirectionalRelationshipInstance{" +
                partyRoleRelationshipType +
                ": '" + name + "'" +
                '}';
    }

}


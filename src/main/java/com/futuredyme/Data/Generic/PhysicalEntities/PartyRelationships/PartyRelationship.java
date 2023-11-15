package com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships;


import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import jakarta.persistence.*;

import java.util.Objects;

@Table(uniqueConstraints={
        @UniqueConstraint(columnNames = {"from_party", "to_party", "party_relationship_type", "name"})
})
@Entity
public class PartyRelationship {
    @Id
    @GeneratedValue
    @Column(name = "party_relationship_id")
    private Long partyRelationshipId;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @JoinColumn(name = "party_relationship_type")
    private PartyRelationshipType partyRelationshipType;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_party")
    private Party fromParty;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_party")
    private Party toParty;

    public PartyRelationship(String name) {
        this.name = name;

    }

    public PartyRelationship(String name, PartyRelationshipType partyRelationshipType) {
        setName(name);
        this.partyRelationshipType = partyRelationshipType;
    }

    public PartyRelationship() {
    }

    public Party getFromParty() {
        return fromParty;
    }

    public PartyRelationship setFromParty(Party fromParty) {
        this.fromParty = fromParty;
        return this;
    }

    public Party getToParty() {
        return toParty;
    }

    public PartyRelationship setToParty(Party toParty) {
        this.toParty = toParty;
        return this;
    }

    public PartyRelationshipType getPartyRelationshipType() {
        return partyRelationshipType;
    }

    public PartyRelationship setPartyRelationshipType(PartyRelationshipType partyRelationshipType) {
        this.partyRelationshipType = partyRelationshipType;
        return this;

    }

    public Long getPartyRelationshipId() {
        return partyRelationshipId;
    }

    public void setPartyRelationshipId(Long subjectId) {
        this.partyRelationshipId = subjectId;
    }

    public String getName() {
        return name;
    }

    public void setName(String subjectName) {
        this.name = subjectName;
    }

    @Override
    public int hashCode() {
        if (partyRelationshipId != null) return Objects.hash(partyRelationshipId);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (PartyRelationship) obj;
        if (partyRelationshipId != null && that.getPartyRelationshipId() != null)
            return partyRelationshipId.equals(that.getPartyRelationshipId());
        else return Objects.equals(this.name, that.getName());
    }

    @Override
    public String toString() {
        return "DirectionalRelationshipInstance{" +
                partyRelationshipType +
                ": '" + name + "'" +
                '}';
    }

}


package com.futuredyme.Generic.MetaData.Relationships;


import com.futuredyme.Generic.MetaData.Types.PartyRelationshipType;
import com.futuredyme.Generic.Data.Party.Party;
import jakarta.persistence.*;

import java.util.Objects;

@Table(name = "party_relationship", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"from_party", "to_party", "party_relationship_type", "name"})
})
@Entity
public class PartyRelationship {
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Long id;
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

    public Long getId() {
        return id;
    }

    public void setId(Long subjectId) {
        this.id = subjectId;
    }

    public String getName() {
        return name;
    }

    public void setName(String subjectName) {
        this.name = subjectName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartyRelationship that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(partyRelationshipType, that.getPartyRelationshipType()) && Objects.equals(fromParty, that.getFromParty()) && Objects.equals(toParty, that.getToParty());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, partyRelationshipType, fromParty, toParty);
    }

    @Override
    public String toString() {
        return "DirectionalRelationshipInstance{" +
                partyRelationshipType +
                ": '" + name + "'" +
                '}';
    }

}


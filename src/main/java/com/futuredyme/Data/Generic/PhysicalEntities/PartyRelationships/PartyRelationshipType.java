package com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships;


import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
@Entity
public class PartyRelationshipType {

    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "partyRelationshipType", fetch = FetchType.LAZY)
    Set<PartyRelationship> partyRelationships = new HashSet<>();
    @Id
    @GeneratedValue
    private Long partyRelationshipTypeId;
    @ManyToOne(fetch = FetchType.LAZY)
    private PartyRelationshipType parentType;
    @OneToMany(mappedBy = "parentType", fetch = FetchType.LAZY)
    private Set<PartyRelationshipType> childTypeSet = new HashSet<>();

    public PartyRelationshipType() {
    }

    public PartyRelationshipType(String name) {
        this.name = name;
    }

    public Set<PartyRelationship> getRelationshipInstances() {
        return partyRelationships;
    }

    public PartyRelationshipType setPartyRelationshipInstances(Set<PartyRelationship> partyRelationships) {
        this.partyRelationships = partyRelationships;
        return this;
    }

    public PartyRelationshipType getParentType() {
        return parentType;
    }

    public PartyRelationshipType setParentType(PartyRelationshipType parentType) {
        this.parentType = parentType;
        return this;
    }

    public Set<PartyRelationshipType> getChildTypeSet() {
        return childTypeSet;
    }

    public PartyRelationshipType setChildTypeSet(Set<PartyRelationshipType> childTypeSet) {
        this.childTypeSet = childTypeSet;
        return this;
    }

    public Long getPartyRelationshipTypeId() {
        return partyRelationshipTypeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed entity type";
    }

    @Override
    public int hashCode() {
        if (partyRelationshipTypeId != null)
            return Objects.hash(partyRelationshipTypeId);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartyRelationshipType that)) return false;
        if (partyRelationshipTypeId != null && that.getPartyRelationshipTypeId() != null)
            return Objects.equals(partyRelationshipTypeId, that.getPartyRelationshipTypeId());
        else return Objects.equals(name, that.getName());
    }

    @Override
    public String toString() {
        return "DirectionalRelationshipType{" +
                "'" + name + '\'' +
                '}';
    }
}
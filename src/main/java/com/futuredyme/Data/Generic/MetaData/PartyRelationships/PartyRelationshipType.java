package com.futuredyme.Data.Generic.MetaData.PartyRelationships;


import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
@Entity
@Table(name = "party_relationship_type")
public class PartyRelationshipType {

    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "partyRelationshipType", fetch = FetchType.LAZY)
    Set<PartyRelationship> partyRelationships = new HashSet<>();
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    private PartyRelationshipType parentType;
    @OneToMany(mappedBy = "parentType", fetch = FetchType.LAZY)
    private Set<PartyRelationshipType> childTypeSet = new HashSet<>();

    @Column(name = "hierarchical", nullable = false)
    private Boolean hierarchical = false;

    public Boolean getHierarchical() {
        return hierarchical;
    }

    public void setHierarchical(Boolean hierarchical) {
        this.hierarchical = hierarchical;
    }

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

    public Long getId() {
        return id;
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
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartyRelationshipType that)) return false;
        return Objects.equals(name, that.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "DirectionalRelationshipType{" +
                "'" + name + '\'' +
                '}';
    }
}
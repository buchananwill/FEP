package com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
public class HierarchicalPartyRelationshipType {

    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "hierarchicalPartyRelationshipType", fetch = FetchType.LAZY)
    List<HierarchicalPartyRelationship> hierarchicalPartyRelationships = new ArrayList<>();
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Long hierarchicalPartyRelationshipTypeId;
    @ManyToOne(fetch = FetchType.LAZY)
    private HierarchicalPartyRelationshipType parentType;
    @OneToMany(mappedBy = "parentType", fetch = FetchType.LAZY)
    private List<HierarchicalPartyRelationshipType> childTypeSet = new ArrayList<>();

    public HierarchicalPartyRelationshipType() {
    }

    public List<HierarchicalPartyRelationshipType> getChildrenRecursively() {
        List<HierarchicalPartyRelationshipType> list = childTypeSet.stream().map(HierarchicalPartyRelationshipType::getChildrenRecursively).flatMap(List::stream).toList();
        List<HierarchicalPartyRelationshipType> hierarchicalPartyRelationshipTypes = new ArrayList<>(list);
        hierarchicalPartyRelationshipTypes.addAll(this.childTypeSet);
        return hierarchicalPartyRelationshipTypes;
    }

    public HierarchicalPartyRelationshipType(String name) {
        this.name = name;
    }

    public List<HierarchicalPartyRelationship> getRelationshipInstances() {
        return hierarchicalPartyRelationships;
    }

    private HierarchicalPartyRelationshipType setRelationshipInstances(List<HierarchicalPartyRelationship> hierarchicalPartyRelationships) {
        this.hierarchicalPartyRelationships = hierarchicalPartyRelationships;
        return this;
    }

    public HierarchicalPartyRelationshipType getParentType() {
        return parentType;
    }

    public HierarchicalPartyRelationshipType setParentType(HierarchicalPartyRelationshipType parentType) {
        this.parentType = parentType;
        return this;
    }

    public List<HierarchicalPartyRelationshipType> getChildTypeSet() {
        return childTypeSet;
    }

    public HierarchicalPartyRelationshipType setChildTypeSet(List<HierarchicalPartyRelationshipType> childTypeSet) {
        this.childTypeSet = childTypeSet;
        return this;
    }

    public Long getHierarchicalPartyRelationshipTypeId() {
        return hierarchicalPartyRelationshipTypeId;
    }

    private HierarchicalPartyRelationshipType setHierarchicalPartyRelationshipTypeId(Long conceptualAssetTypeId) {
        this.hierarchicalPartyRelationshipTypeId = conceptualAssetTypeId;
        return this;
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
        if (hierarchicalPartyRelationshipTypeId != null)
            return Objects.hash(hierarchicalPartyRelationshipTypeId);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HierarchicalPartyRelationshipType that)) return false;
        if (hierarchicalPartyRelationshipTypeId != null && that.getHierarchicalPartyRelationshipTypeId() != null)
            return Objects.equals(hierarchicalPartyRelationshipTypeId, that.getHierarchicalPartyRelationshipTypeId());
        else return Objects.equals(name, that.getName());
    }

    @Override
    public String toString() {
        return "HierarchicalPartyRelationshipType{" +
                "'" + name + '\'' +
                '}';
    }

}

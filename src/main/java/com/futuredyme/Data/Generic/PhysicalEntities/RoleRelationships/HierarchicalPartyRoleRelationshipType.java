package com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships;

import jakarta.persistence.*;

import java.util.*;

@Entity
public class HierarchicalPartyRoleRelationshipType {

    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "hierarchicalPartyRoleRelationshipType")
    List<HierarchicalPartyRoleRelationship> hierarchicalPartyRoleRelationships = new ArrayList<>();
    @Id
    @GeneratedValue
    private Long hierarchicalPartyRoleRelationshipTypeId;
    @ManyToOne
    private HierarchicalPartyRoleRelationshipType parentType;
    @OneToMany(mappedBy = "parentType")
    private List<HierarchicalPartyRoleRelationshipType> childTypeSet = new ArrayList<>();

    public HierarchicalPartyRoleRelationshipType() {
    }

    public List<HierarchicalPartyRoleRelationshipType> getChildrenRecursively() {
        List<HierarchicalPartyRoleRelationshipType> list = childTypeSet.stream().map(HierarchicalPartyRoleRelationshipType::getChildrenRecursively).flatMap(List::stream).toList();
        List<HierarchicalPartyRoleRelationshipType> hierarchicalPartyRoleRelationshipTypes = new ArrayList<>(list);
        hierarchicalPartyRoleRelationshipTypes.addAll(this.childTypeSet);
        return hierarchicalPartyRoleRelationshipTypes;
    }

    public HierarchicalPartyRoleRelationshipType(String name) {
        this.name = name;
    }

    public List<HierarchicalPartyRoleRelationship> getRelationshipInstances() {
        return hierarchicalPartyRoleRelationships;
    }

    private HierarchicalPartyRoleRelationshipType setRelationshipInstances(List<HierarchicalPartyRoleRelationship> hierarchicalPartyRoleRelationships) {
        this.hierarchicalPartyRoleRelationships = hierarchicalPartyRoleRelationships;
        return this;
    }

    public HierarchicalPartyRoleRelationshipType getParentType() {
        return parentType;
    }

    public HierarchicalPartyRoleRelationshipType setParentType(HierarchicalPartyRoleRelationshipType parentType) {
        this.parentType = parentType;
        return this;
    }

    public List<HierarchicalPartyRoleRelationshipType> getChildTypeSet() {
        return childTypeSet;
    }

    public HierarchicalPartyRoleRelationshipType setChildTypeSet(List<HierarchicalPartyRoleRelationshipType> childTypeSet) {
        this.childTypeSet = childTypeSet;
        return this;
    }

    public Long getHierarchicalPartyRoleRelationshipTypeId() {
        return hierarchicalPartyRoleRelationshipTypeId;
    }

    private HierarchicalPartyRoleRelationshipType setHierarchicalPartyRoleRelationshipTypeId(Long conceptualAssetTypeId) {
        this.hierarchicalPartyRoleRelationshipTypeId = conceptualAssetTypeId;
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
        if (hierarchicalPartyRoleRelationshipTypeId != null)
            return Objects.hash(hierarchicalPartyRoleRelationshipTypeId);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HierarchicalPartyRoleRelationshipType that)) return false;
        if (hierarchicalPartyRoleRelationshipTypeId != null && that.getHierarchicalPartyRoleRelationshipTypeId() != null)
            return Objects.equals(hierarchicalPartyRoleRelationshipTypeId, that.getHierarchicalPartyRoleRelationshipTypeId());
        else return Objects.equals(name, that.getName());
    }

    @Override
    public String toString() {
        return "HierarchicalPartyRoleRelationshipType{" +
                "'" + name + '\'' +
                '}';
    }

}

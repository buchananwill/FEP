package com.futuredyme.Generic.MetaData.Types;

import com.futuredyme.Generic.MetaData.Relationships.HierarchicalPartyRoleRelationship;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "hierarchical_party_relationship_type")
public class HierarchicalPartyRoleRelationshipType {

    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "hierarchicalPartyRoleRelationshipType", fetch = FetchType.LAZY)
    List<HierarchicalPartyRoleRelationship> hierarchicalPartyRoleRelationships = new ArrayList<>();
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    private HierarchicalPartyRoleRelationshipType parentType;
    @OneToMany(mappedBy = "parentType", fetch = FetchType.LAZY)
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
    public int hashCode() {
        if (id != null)
            return Objects.hash(id);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HierarchicalPartyRoleRelationshipType that)) return false;
        if (id != null && that.getId() != null)
            return Objects.equals(id, that.getId());
        else return Objects.equals(name, that.getName());
    }

    @Override
    public String toString() {
        return "HierarchicalPartyRelationshipType{" +
                "'" + name + '\'' +
                '}';
    }

}

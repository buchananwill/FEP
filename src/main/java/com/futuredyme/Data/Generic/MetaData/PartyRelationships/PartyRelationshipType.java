package com.futuredyme.Data.Generic.MetaData.PartyRelationships;


import com.futuredyme.Data.Generic.Interfaces.TypeFor;
import jakarta.persistence.*;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
@Entity
@Table(name = "party_relationship_type", uniqueConstraints = {
        @UniqueConstraint(name = "uc_party_relationship_type_name", columnNames = {"name"})
})
public class PartyRelationshipType implements TypeFor<PartyRelationship, PartyRelationshipType> {

    @Column(nullable = false)
    private String name;
    @OneToMany(mappedBy = "type", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Collection<PartyRelationship> entities = new HashSet<>();

    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    private PartyRelationshipType parentType;
    @OneToMany(mappedBy = "parentType", fetch = FetchType.LAZY)
    private Set<PartyRelationshipType> childTypeSet = new HashSet<>();

    @Column(name = "hierarchical", nullable = false)
    private Boolean hierarchical = false;

    protected PartyRelationshipType() {
    }

    public PartyRelationshipType(String name) {
        this.name = name;
    }

    public Boolean getHierarchical() {
        return hierarchical;
    }

    public void setHierarchical(Boolean hierarchical) {
        this.hierarchical = hierarchical;
    }

    @Override
    public Collection<PartyRelationship> getEntities() {
        return entities;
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

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed entity type";
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartyRelationshipType that)) return false;
        return Objects.equals(name, that.getName());
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    @Override
    public String toString() {
        return "DirectionalRelationshipType{" +
                "'" + name + '\'' +
                '}';
    }
}
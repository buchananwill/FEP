package com.futuredyme.Entities.Party.Graph;


import com.futuredyme.Dto.Generic.Types.PartyNodeRelationshipTypeDto;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import jakarta.persistence.*;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
@Entity
@Table(name = "party_relationship_type", uniqueConstraints = {
        @UniqueConstraint(name = "uc_party_relationship_type_name", columnNames = {"name"})
})
public class PartyNodeRelationshipType implements TypeFor<PartyNodeRelationship, PartyNodeRelationshipType, PartyNodeRelationshipTypeDto>, SelfSerializing<PartyNodeRelationshipType, PartyNodeRelationshipTypeDto, Long> {

    @Column(nullable = false)
    private String name;
    @OneToMany(mappedBy = "type", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Collection<PartyNodeRelationship> entities = new HashSet<>();

    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    private PartyNodeRelationshipType parentType;
    @OneToMany(mappedBy = "parentType", fetch = FetchType.LAZY)
    private Set<PartyNodeRelationshipType> childTypeSet = new HashSet<>();

    @Column(name = "hierarchical", nullable = false)
    private Boolean hierarchical = false;

    protected PartyNodeRelationshipType() {
    }

    public PartyNodeRelationshipType(String name) {
        this.name = name;
    }

    public Boolean getHierarchical() {
        return hierarchical;
    }

    public void setHierarchical(Boolean hierarchical) {
        this.hierarchical = hierarchical;
    }

    @Override
    public Collection<PartyNodeRelationship> getEntities() {
        return entities;
    }

    public PartyNodeRelationshipType getParentType() {
        return parentType;
    }

    public PartyNodeRelationshipType setParentType(PartyNodeRelationshipType parentType) {
        this.parentType = parentType;
        return this;
    }

    public Set<PartyNodeRelationshipType> getChildTypeSet() {
        return childTypeSet;
    }

    public PartyNodeRelationshipType setChildTypeSet(Set<PartyNodeRelationshipType> childTypeSet) {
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
        if (!(o instanceof PartyNodeRelationshipType that)) return false;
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

    @Override
    public PartyNodeRelationshipTypeDto convertToDto() {
        return new PartyNodeRelationshipTypeDto(getId(), getName(), getHierarchical());
    }
}
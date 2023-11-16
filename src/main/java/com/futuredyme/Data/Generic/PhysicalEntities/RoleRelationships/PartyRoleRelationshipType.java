package com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships;


import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * I *think* this class is superfluous. It seems like a PartyRoleRelationship would be defined in fact by the RoleType itself.
 * A ServiceRoleType inherently describes the nature of the service passing from provider to user, so the Relationship does not need a substantive type.
 * An Education ServiceRoleType forms a Teaching RoleRelationship from the Education Provider to the Student User.
 * An Education ServiceRoleType forms an Employment RoleRelationship from the Education ServiceProductProvider (Teacher) to the Departmental User (Employer)
 * TODO: Remove this class. Add a ServiceRoleType
 * */
@Entity
public class PartyRoleRelationshipType {

    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "partyRoleRelationshipType")
    Set<PartyRoleRelationship> partyRoleRelationships = new HashSet<>();
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne
    private PartyRoleRelationshipType parentType;
    @OneToMany(mappedBy = "parentType")
    private Set<PartyRoleRelationshipType> childTypeSet = new HashSet<>();

    public PartyRoleRelationshipType() {
    }

    public PartyRoleRelationshipType(String name) {
        this.name = name;
    }

    public Set<PartyRoleRelationship> getDirectionalRelationshipInstances() {
        return partyRoleRelationships;
    }

    public PartyRoleRelationshipType setPartyRoleRelationshipInstances(Set<PartyRoleRelationship> partyRoleRelationships) {
        this.partyRoleRelationships = partyRoleRelationships;
        return this;
    }

    public PartyRoleRelationshipType getParentType() {
        return parentType;
    }

    public PartyRoleRelationshipType setParentType(PartyRoleRelationshipType parentType) {
        this.parentType = parentType;
        return this;
    }

    public Set<PartyRoleRelationshipType> getChildTypeSet() {
        return childTypeSet;
    }

    public PartyRoleRelationshipType setChildTypeSet(Set<PartyRoleRelationshipType> childTypeSet) {
        this.childTypeSet = childTypeSet;
        return this;
    }

    public Long getId() {
        return id;
    }

    public PartyRoleRelationshipType setId(Long conceptualAssetTypeId) {
        this.id = conceptualAssetTypeId;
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
        if (id != null)
            return Objects.hash(id);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartyRoleRelationshipType that)) return false;
        if (id != null && that.getId() != null)
            return Objects.equals(id, that.getId());
        else return Objects.equals(name, that.getName());
    }

    @Override
    public String toString() {
        return "DirectionalRelationshipType{" +
                "'" + name + '\'' +
                '}';
    }
}
package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

/**
 * TODO Create circular hierarchy check for the prerequisite and dependent roles.
 * */
@Entity
public class UserRoleType extends AbstractPartyRoleType {
    @ManyToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Set<UserRoleType> preRequisiteRoles = new HashSet<>();
    @ManyToMany(mappedBy = "preRequisiteRoles", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Set<UserRoleType> dependentRoles = new HashSet<>();
    @ManyToOne
    private UserRoleType parentType;
    @OneToMany(mappedBy = "parentType", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Set<UserRoleType> childTypes = new HashSet<>();

    public UserRoleType(String userTypeName) {
        super();
        setName(userTypeName);
    }

    public UserRoleType() {
    }

    public UserRoleType getParentType() {
        return parentType;
    }

    public void setParentType(UserRoleType parentType) {
        this.parentType = parentType;
    }

    public Set<UserRoleType> getChildTypes() {
        return childTypes;
    }

    public void setChildTypes(Set<UserRoleType> childrenTypes) {
        this.childTypes = childrenTypes;
    }

    public Set<UserRoleType> getDependentRoles() {
        return dependentRoles;
    }

    public void setDependentRoles(Set<UserRoleType> dependentRoles) {
        this.dependentRoles = dependentRoles;
    }

    public Set<UserRoleType> getPreRequisiteRoles() {
        return preRequisiteRoles;
    }

    public void setPreRequisiteRoles(Set<UserRoleType> preRequisiteRoles) {
        this.preRequisiteRoles = preRequisiteRoles;
    }
}


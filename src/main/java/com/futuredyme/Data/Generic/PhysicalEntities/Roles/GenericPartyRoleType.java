package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class GenericPartyRoleType extends AbstractPartyRoleType {

    @OneToMany(mappedBy = "partyRoleType", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    Set<ServicePartyRole> servicePartyRoles = new HashSet<>();
    @ManyToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<GenericPartyRoleType> preRequisiteRoles = new HashSet<>();
    @ManyToMany(mappedBy = "preRequisiteRoles", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<GenericPartyRoleType> dependentRoles = new HashSet<>();
    @ManyToOne(fetch = FetchType.LAZY)
    private GenericPartyRoleType parentType;
    @OneToMany(mappedBy = "parentType", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<GenericPartyRoleType> childrenTypes = new HashSet<>();

    public GenericPartyRoleType() {
    }

    public GenericPartyRoleType(String name) {
        this.name = name;
    }

    public GenericPartyRoleType getParentType() {
        return parentType;
    }

    public void setParentType(GenericPartyRoleType parentType) {
        this.parentType = parentType;
    }

    public Set<GenericPartyRoleType> getChildrenTypes() {
        return childrenTypes;
    }

    public void setChildrenTypes(Set<GenericPartyRoleType> childrenTypes) {
        this.childrenTypes = childrenTypes;
    }

    public Set<GenericPartyRoleType> getDependentRoles() {
        return dependentRoles;
    }

    public void setDependentRoles(Set<GenericPartyRoleType> dependentRoles) {
        this.dependentRoles = dependentRoles;
    }

    public Set<GenericPartyRoleType> getPreRequisiteRoles() {
        return preRequisiteRoles;
    }

    public void setPreRequisiteRoles(Set<GenericPartyRoleType> preRequisiteRoles) {
        this.preRequisiteRoles = preRequisiteRoles;
    }

    public Set<ServicePartyRole> getPartyRoleInstances() {
        return servicePartyRoles;
    }

    public void setPartyRoleInstances(Set<ServicePartyRole> servicePartyRolesOfTypeInstance) {
        this.servicePartyRoles = servicePartyRolesOfTypeInstance;
    }
}


package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * TODO Create circular hierarchy check for the prerequisite and dependent roles.
 * TODO Add a competency rating for provider role instances.
 *
 * */
@Entity
public class ProviderRoleType extends AbstractPartyRoleType {

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private ServiceProductCategory serviceProviderCategory;
    @ManyToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<ProviderRoleType> preRequisiteRoles = new ArrayList<>();
    @ManyToMany(mappedBy = "preRequisiteRoles", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<ProviderRoleType> dependentRoles = new ArrayList<>();
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private ProviderRoleType parentType;
    @OneToMany(mappedBy = "parentType", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<ProviderRoleType> childTypes = new ArrayList<>();

    public ProviderRoleType(String teacherRoleTypeName) {
        super();
        this.setName(teacherRoleTypeName);
    }

    public ProviderRoleType() {
    }

    public ServiceProductCategory getServiceProviderCategory() {
        return serviceProviderCategory;
    }

    public void setServiceProviderCategory(ServiceProductCategory serviceProviderCategory) {
        this.serviceProviderCategory = serviceProviderCategory;
    }

    public ProviderRoleType getParentType() {
        return parentType;
    }

    public void setParentType(ProviderRoleType parentType) {
        this.parentType = parentType;
    }

    public List<ProviderRoleType> getChildTypes() {
        return childTypes;
    }

    public void setChildTypes(List<ProviderRoleType> childrenTypes) {
        this.childTypes = childrenTypes;
    }

    public List<ProviderRoleType> getDependentRoles() {
        return dependentRoles;
    }

    public void setDependentRoles(List<ProviderRoleType> dependentRoles) {
        this.dependentRoles = dependentRoles;
    }

    public List<ProviderRoleType> getPreRequisiteRoles() {
        return preRequisiteRoles;
    }

    public void setPreRequisiteRoles(List<ProviderRoleType> preRequisiteRoles) {
        this.preRequisiteRoles = preRequisiteRoles;
    }
}

package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * TODO Create circular hierarchy check for the prerequisite and dependent roles.
 * TODO Add a competency rating for provider role instances.
 *
 * */
@Entity
public class ServiceRoleType extends AbstractPartyRoleType {

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private ServiceProductCategory serviceProviderCategory;
    @ManyToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<ServiceRoleType> preRequisiteRoles = new ArrayList<>();
    @ManyToMany(mappedBy = "preRequisiteRoles", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<ServiceRoleType> dependentRoles = new ArrayList<>();
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private ServiceRoleType parentType;
    @OneToMany(mappedBy = "parentType", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<ServiceRoleType> childTypes = new ArrayList<>();

    public ServiceRoleType(String teacherRoleTypeName) {
        super();
        this.setName(teacherRoleTypeName);
    }

    public ServiceRoleType() {
    }

    public ServiceProductCategory getServiceProviderCategory() {
        return serviceProviderCategory;
    }

    public void setServiceProviderCategory(ServiceProductCategory serviceProviderCategory) {
        this.serviceProviderCategory = serviceProviderCategory;
    }

    public ServiceRoleType getParentType() {
        return parentType;
    }

    public void setParentType(ServiceRoleType parentType) {
        this.parentType = parentType;
    }

    public List<ServiceRoleType> getChildTypes() {
        return childTypes;
    }

    public void setChildTypes(List<ServiceRoleType> childrenTypes) {
        this.childTypes = childrenTypes;
    }

    public List<ServiceRoleType> getDependentRoles() {
        return dependentRoles;
    }

    public void setDependentRoles(List<ServiceRoleType> dependentRoles) {
        this.dependentRoles = dependentRoles;
    }

    public List<ServiceRoleType> getPreRequisiteRoles() {
        return preRequisiteRoles;
    }

    public void setPreRequisiteRoles(List<ServiceRoleType> preRequisiteRoles) {
        this.preRequisiteRoles = preRequisiteRoles;
    }
}

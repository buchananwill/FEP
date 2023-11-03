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
public class ServiceRoleType extends AbstractPartyRoleType {

    @OneToMany(mappedBy = "partyRoleType", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    Set<ServicePartyRole> servicePartyRoles = new HashSet<>();
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "service_product_category_id")
    private ServiceProductCategory serviceProductCategory;
    @ManyToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<ServiceRoleType> preRequisiteRoles = new ArrayList<>();
    @ManyToMany(mappedBy = "preRequisiteRoles", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<ServiceRoleType> dependentRoles = new ArrayList<>();
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private ServiceRoleType parentType;
    @OneToMany(mappedBy = "parentType", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private List<ServiceRoleType> childTypes = new ArrayList<>();

    public ServiceRoleType(String serviceRoleTypeName, ServiceProductCategory serviceProductCategory) {
        super();
        this.setName(serviceRoleTypeName);
        this.setServiceProductCategory(serviceProductCategory);
    }

    public ServiceRoleType() {
    }

    public ServiceProductCategory getServiceProductCategory() {
        return serviceProductCategory;
    }

    public void setServiceProductCategory(ServiceProductCategory serviceProviderCategory) {
        this.serviceProductCategory = serviceProviderCategory;
    }

    public ServiceRoleType getParentType() {
        return parentType;
    }

    public ServiceRoleType setParentType(ServiceRoleType parentType) {
        this.parentType = parentType;
        return this;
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

    public Set<ServicePartyRole> getPartyRoleInstances() {
        return servicePartyRoles;
    }

    public void setPartyRoleInstances(Set<ServicePartyRole> servicePartyRolesOfTypeInstance) {
        this.servicePartyRoles = servicePartyRolesOfTypeInstance;
    }
}

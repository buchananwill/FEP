package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class GenericPartyRoleType extends AbstractPartyRoleType {

    @Id
    @GeneratedValue
    protected Integer id;
    @OneToMany(mappedBy = "partyRoleType", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    Set<ServicePartyRole> servicePartyRoles = new HashSet<>();
    @Column(unique = true)
    String name = "";
    @ManyToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<GenericPartyRoleType> preRequisiteRoles = new HashSet<>();
    @ManyToMany(mappedBy = "preRequisiteRoles", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<GenericPartyRoleType> dependentRoles = new HashSet<>();
    @ManyToOne(fetch = FetchType.LAZY)
    private GenericPartyRoleType parentType;
    @OneToMany(mappedBy = "parentType", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<GenericPartyRoleType> childrenTypes = new HashSet<>();
    private boolean personCanPerformRole = true;
    private boolean partyGroupCanPerformRole = true;
    private long roleInstanceLimit = Long.MAX_VALUE;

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

    @Override
    public boolean checkPartyCanPerformRole(Party proposedParty) {
         return (personCanPerformRole && proposedParty.getClass() == Person.class) ||
                 (partyGroupCanPerformRole && proposedParty.getClass() == PartyGroup.class);
    }

    @Override
    public long getRoleInstanceLimit() {
        return roleInstanceLimit;
    }

    @Override
    public void setRoleInstanceLimit(long roleInstanceLimit) {
        this.roleInstanceLimit = roleInstanceLimit;
    }

    @Override
    public boolean isPartyGroupCanPerformRole() {
        return partyGroupCanPerformRole;
    }

    @Override
    public void setPartyGroupCanPerformRole(boolean partyGroupCanPerformRole) {
        this.partyGroupCanPerformRole = partyGroupCanPerformRole;
    }

    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;

    }

    @PrePersist
    private void setGenericName() {
        if (name.isEmpty()) name = "unnamed party role type";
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
        if (o == null || getClass() != o.getClass()) return false;
        AbstractPartyRoleType that = (AbstractPartyRoleType) o;
        if (id != null && that.getId() != null)
            return Objects.equals(id, that.getId());
        else return Objects.equals(name, that.getName());
    }

    @Override
    public String toString() {
        return "PartyRoleType{" +
                "'" + name + '\'' +
                '}';
    }

    @Override
    public boolean isPersonCanPerformRole() {
        return personCanPerformRole;
    }

    @Override
    public void setPersonCanPerformRole(boolean personCanPerformRole) {
        this.personCanPerformRole = personCanPerformRole;
    }
}


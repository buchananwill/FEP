package com.futuredyme.Data.Generic.PhysicalEntities.Roles;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import jakarta.persistence.*;

import java.util.*;

/**
 * TODO PreRequisite and Dependent can be handLed if necessary by the use of child/parent types: in order to acquire a child RoleType (more specific) a Party must first be assigned to the parent RoleType
 * TODO Add a competency rating for provider role instances.
 *
 * */
@Entity
public class ServiceRoleType {

    @Id
    @GeneratedValue
    protected Integer id;

    String name = "";
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "service_product_type_id")
    private ServiceProductType serviceProductType;

    private boolean personCanPerformRole = true;
    private boolean partyGroupCanPerformRole = true;
    private long roleInstanceLimit = Long.MAX_VALUE;
    @OneToMany(mappedBy = "userRoleType")
    private Collection<UserPartyRole> userPartyRole;

    public ServiceRoleType() {
    }

    private ServiceRoleType(Builder builder) {
        super();
        setServiceProductType(builder.getServiceProductType());
        setName(builder.getName());
        setRoleInstanceLimit(builder.getRoleInstanceLimit());
        setPartyGroupCanPerformRole(builder.isPartyGroupCanPerformRole());
        setPersonCanPerformRole(builder.isPersonCanPerformRole());
    }

    public boolean checkPartyCanPerformRole(Party proposedParty) {
         return (personCanPerformRole && proposedParty.getClass() == Person.class) ||
                 (partyGroupCanPerformRole && proposedParty.getClass() == PartyGroup.class);
    }

    public long getRoleInstanceLimit() {
        return roleInstanceLimit;
    }

    public void setRoleInstanceLimit(long roleInstanceLimit) {
        this.roleInstanceLimit = roleInstanceLimit;
    }

    public boolean isPartyGroupCanPerformRole() {
        return partyGroupCanPerformRole;
    }

    public void setPartyGroupCanPerformRole(boolean partyGroupCanPerformRole) {
        this.partyGroupCanPerformRole = partyGroupCanPerformRole;
    }

    public Integer getId() {
        return id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, serviceProductType);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceRoleType that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceProductType, that.getServiceProductType());
    }

    public String getName() {
        return name;
    }

    public ServiceProductType getServiceProductType() {
        return serviceProductType;
    }

    public void setServiceProductType(ServiceProductType serviceProviderType) {
        this.serviceProductType = serviceProviderType;
    }

    public void setName(String name) {
        this.name = name;

    }

    @Override
    public String toString() {
        return "PartyRoleType{" +
                "'" + name + '\'' +
                '}';
    }

    public boolean isPersonCanPerformRole() {
        return personCanPerformRole;
    }

    public void setPersonCanPerformRole(boolean personCanPerformRole) {
        this.personCanPerformRole = personCanPerformRole;
    }

    @PrePersist
    private void setGenericName() {
        if (name.isEmpty()) name = "unnamed party role type";
    }

    public Collection<UserPartyRole> getUserPartyRole() {
        return userPartyRole;
    }

    public void setUserPartyRole(Collection<UserPartyRole> userPartyRole) {
        this.userPartyRole = userPartyRole;
    }

    public static class Builder {
        private final ServiceProductType serviceProductType;
        private String name;
        private int roleInstanceLimit = Integer.MAX_VALUE;
        private boolean personCanPerformRole = true;
        private boolean partyGroupCanPerformRole = true;

        public Builder(ServiceProductType serviceProductType) {
            this.serviceProductType = serviceProductType;
            this.name = serviceProductType.getName();
        }

        public String getName() {
            return name;
        }

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        public int getRoleInstanceLimit() {
            return roleInstanceLimit;
        }

        public ServiceRoleType.Builder setRoleInstanceLimit(int roleInstanceLimit) {
            this.roleInstanceLimit = roleInstanceLimit;
            return this;
        }

        public boolean isPersonCanPerformRole() {
            return personCanPerformRole;
        }

        public ServiceRoleType.Builder setPersonCanPerformRole(boolean personCanPerformRole) {
            this.personCanPerformRole = personCanPerformRole;
            return this;
        }

        public boolean isPartyGroupCanPerformRole() {
            return partyGroupCanPerformRole;
        }

        public ServiceRoleType.Builder setPartyGroupCanPerformRole(boolean partyGroupCanPerformRole) {
            this.partyGroupCanPerformRole = partyGroupCanPerformRole;
            return this;
        }

        public ServiceProductType getServiceProductType() {
            return serviceProductType;
        }

        public ServiceRoleType build() {
            return new ServiceRoleType(this);
        }
    }

    @OneToMany(mappedBy = "providerRoleType")
    private Collection<ProviderPartyRole> providerPartyRole;

    public Collection<ProviderPartyRole> getProviderPartyRole() {
        return providerPartyRole;
    }

    public void setProviderPartyRole(Collection<ProviderPartyRole> providerPartyRole) {
        this.providerPartyRole = providerPartyRole;
    }
}

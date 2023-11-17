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
@Table(
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"name", "service_product_type_id"})
        }
)
public class ServiceRoleType extends AbstractPartyRoleType {

    @Id
    @GeneratedValue
    protected Integer id;
    @OneToMany(mappedBy = "userRoleType", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    Set<UserPartyRole> userPartyRoles = new HashSet<>();
    @OneToMany(mappedBy = "providerRoleType", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    Set<ProviderPartyRole> providerPartyRoles = new HashSet<>();

    String name = "";
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "service_product_type_id")
    private ServiceProductType serviceProductType;

    private boolean personCanPerformRole = true;
    private boolean partyGroupCanPerformRole = true;
    private long roleInstanceLimit = Long.MAX_VALUE;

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

    public Set<UserPartyRole> getUserPartyRoles() {
        return userPartyRoles;
    }

    public Set<ProviderPartyRole> getProviderPartyRoles() {
        return providerPartyRoles;
    }

    public ServiceProductType getServiceProductType() {
        return serviceProductType;
    }

    public void setServiceProductType(ServiceProductType serviceProviderType) {
        this.serviceProductType = serviceProviderType;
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
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;

    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceRoleType that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceProductType, that.getServiceProductType());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, serviceProductType);
    }

    @Override
    public boolean isPersonCanPerformRole() {
        return personCanPerformRole;
    }

    @Override
    public void setPersonCanPerformRole(boolean personCanPerformRole) {
        this.personCanPerformRole = personCanPerformRole;
    }

    @PrePersist
    private void setGenericName() {
        if (name.isEmpty()) name = "unnamed party role type";
    }

    @Override
    public String toString() {
        return "PartyRoleType{" +
                "'" + name + '\'' +
                '}';
    }

    public static class Builder {
        private final ServiceProductType serviceProductType;

        public String getName() {
            return name;
        }

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        private String name;

        private int roleInstanceLimit = Integer.MAX_VALUE;

        private boolean personCanPerformRole = true;

        public int getRoleInstanceLimit() {
            return roleInstanceLimit;
        }

        public boolean isPersonCanPerformRole() {
            return personCanPerformRole;
        }

        public boolean isPartyGroupCanPerformRole() {
            return partyGroupCanPerformRole;
        }

        private boolean partyGroupCanPerformRole = true;

        public ServiceRoleType.Builder setRoleInstanceLimit(int roleInstanceLimit) {
            this.roleInstanceLimit = roleInstanceLimit;
            return this;
        }

        public ServiceRoleType.Builder setPersonCanPerformRole(boolean personCanPerformRole) {
            this.personCanPerformRole = personCanPerformRole;
            return this;
        }

        public ServiceRoleType.Builder setPartyGroupCanPerformRole(boolean partyGroupCanPerformRole) {
            this.partyGroupCanPerformRole = partyGroupCanPerformRole;
            return this;
        }

        public Builder(ServiceProductType serviceProductType) {
            this.serviceProductType = serviceProductType;
            this.name = serviceProductType.getName();
        }

        public ServiceProductType getServiceProductType() {
            return serviceProductType;
        }

        public ServiceRoleType build() {
            return new ServiceRoleType(this);
        }
    }
}

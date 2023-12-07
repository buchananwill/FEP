package com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships;


import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServicePartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.util.Objects;

@Table(name = "party_role_relationship", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"from_party_role", "to_party_role", "service_product_type", "name"})
})
@Entity
public class PartyRoleRelationship {
    @Id
    @GeneratedValue
    @Column(name = "party_role_relationship_id")
    private Integer id;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "service_product_type")
    private ServiceProductType serviceProductType;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "from_party_role")
    private ProviderPartyRole fromPartyRole;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "to_party_role")
    private UserPartyRole toPartyRole;

    public LocalDateTime getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDateTime fromDate) {
        this.fromDate = fromDate;
    }

    public LocalDateTime getThruDate() {
        return thruDate;
    }

    public void setThruDate(LocalDateTime thruDate) {
        this.thruDate = thruDate;
    }

    LocalDateTime fromDate;
    LocalDateTime thruDate;

    public PartyRoleRelationship(@NotNull ServiceProductType serviceProductType,@NotNull ProviderPartyRole provider,@NotNull UserPartyRole user) {
        this.serviceProductType = serviceProductType;
        this.name = serviceProductType.getName();
        this.fromPartyRole = provider;
        this.toPartyRole = user;
        this.setFromDate(LocalDateTime.now());
        provider.getPartyRoleRelationships().add(this);
        user.getPartyRoleRelationships().add(this);
    }

    public PartyRoleRelationship() {
    }

    public ServicePartyRole getFromPartyRole() {
        return fromPartyRole;
    }

    public PartyRoleRelationship setFromPartyRole(ProviderPartyRole fromPartyRole) {
        this.fromPartyRole = fromPartyRole;
        return this;
    }

    public ServicePartyRole getToPartyRole() {
        return toPartyRole;
    }

    public PartyRoleRelationship setToPartyRole(UserPartyRole userPartyRole) {
        this.toPartyRole = userPartyRole;
        return this;
    }

    public ServiceProductType getServiceProductType() {
        return serviceProductType;
    }

    public PartyRoleRelationship setServiceProductType(ServiceProductType serviceProductType) {
        this.serviceProductType = serviceProductType;
        return this;

    }

    public Integer getId() {
        return id;
    }


    public String getName() {
        return name;
    }

    public void setName(String subjectName) {
        this.name = subjectName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartyRoleRelationship that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceProductType, that.getServiceProductType()) && Objects.equals(fromPartyRole, that.getFromPartyRole()) && Objects.equals(toPartyRole, that.getToPartyRole()) && Objects.equals(fromDate, that.getFromDate());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, serviceProductType, fromPartyRole, toPartyRole, fromDate);
    }

    @Override
    public String toString() {
        return "DirectionalRelationshipInstance{" +
                serviceProductType +
                ": '" + name + "'" +
                '}';
    }

}


package com.futuredyme.GenericData.PhysicalEntities.RoleRelationships;


import com.futuredyme.GenericData.PhysicalEntities.Roles.PartyRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import com.futuredyme.GenericData.Services.ServiceProductType;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.util.Objects;

@Table(name = "party_role_relationship", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"from_party_role", "to_party_role", "service_product_type", "name"})
})
@Entity
@Audited
public class PartyRoleRelationship {
    LocalDateTime fromDate;
    LocalDateTime thruDate;
    @Id
    @GeneratedValue
    @Column(name = "party_role_relationship_id")
    private Integer id;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "service_product_type")
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    private ServiceProductType serviceProductType;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "from_party_role")
    private ProviderRole fromPartyRole;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "to_party_role")

    private UserRole toPartyRole;

    public PartyRoleRelationship(@NotNull ServiceProductType serviceProductType, @NotNull ProviderRole provider, @NotNull UserRole user) {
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

    public LocalDateTime getThruDate() {
        return thruDate;
    }

    public void setThruDate(LocalDateTime thruDate) {
        this.thruDate = thruDate;
    }

    public Integer getId() {
        return id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, serviceProductType, fromPartyRole, toPartyRole, fromDate);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartyRoleRelationship that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceProductType, that.getServiceProductType()) && Objects.equals(fromPartyRole, that.getFromPartyRole()) && Objects.equals(toPartyRole, that.getToPartyRole()) && Objects.equals(fromDate, that.getFromDate());
    }

    public String getName() {
        return name;
    }

    public ServiceProductType getServiceProductType() {
        return serviceProductType;
    }

    public PartyRole getFromPartyRole() {
        return fromPartyRole;
    }

    public PartyRoleRelationship setFromPartyRole(ProviderRole fromPartyRole) {
        this.fromPartyRole = fromPartyRole;
        return this;
    }

    public PartyRole getToPartyRole() {
        return toPartyRole;
    }

    public LocalDateTime getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDateTime fromDate) {
        this.fromDate = fromDate;
    }

    public PartyRoleRelationship setToPartyRole(UserRole userRole) {
        this.toPartyRole = userRole;
        return this;
    }

    public PartyRoleRelationship setServiceProductType(ServiceProductType serviceProductType) {
        this.serviceProductType = serviceProductType;
        return this;

    }

    public void setName(String subjectName) {
        this.name = subjectName;
    }

    @Override
    public String toString() {
        return "DirectionalRelationshipInstance{" +
                serviceProductType +
                ": '" + name + "'" +
                '}';
    }

}


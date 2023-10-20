package com.futuredyme.Data.Generic.ConceptualEntities;

import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public final class ServiceProductGroup extends ServiceProduct {

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    private ServiceProductGroupType serviceProductGroupType;

    private String groupName;
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "service_product_group_members",
            joinColumns = @JoinColumn(name = "service_product_group_id"),
            inverseJoinColumns = @JoinColumn(name = "service_product_id")
    )

    private Set<ServiceProduct> serviceProductGroupMembers = new HashSet<>();

    public ServiceProductGroup(String name) {
        setName(name);
        setGroupName(name);
    }

    public ServiceProductGroup() {
    }

    public ServiceProductGroup(String name, ServiceProductType serviceProductType, ServiceProductGroupType serviceProductGroupType, @NotNull Collection<ServiceProduct> serviceProductGroupMembers) {
        this.setName(name);
        this.serviceProductGroupType = serviceProductGroupType;
        this.serviceProductGroupMembers.addAll(serviceProductGroupMembers);
        this.setServiceProductType(serviceProductType);
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Set<ServiceProduct> getServiceProductGroupMembers() {
        return serviceProductGroupMembers;
    }

    public void setServiceProductGroupMembers(Set<ServiceProduct> serviceProductGroupMembers) {
        this.serviceProductGroupMembers = serviceProductGroupMembers;
    }

    public ServiceProductGroupType getServiceProductGroupType() {
        return serviceProductGroupType;
    }

    public void setServiceProductGroupType(ServiceProductGroupType serviceProductGroupType) {
        this.serviceProductGroupType = serviceProductGroupType;
    }


    public Set<ServiceProduct> getFlattenedServiceProductSet() {
        Set<ServiceProduct> flattenedServiceProducts = new HashSet<>();
        flattenedServiceProducts.add(this);
        for (ServiceProduct serviceProductGroupMember : serviceProductGroupMembers) {
            if (serviceProductGroupMember instanceof ServiceProductGroup nestedGroup && !serviceProductGroupMember.equals(this)) {
                flattenedServiceProducts.addAll(nestedGroup.getFlattenedServiceProductSet());
            } else flattenedServiceProducts.add(serviceProductGroupMember);
        }
        return flattenedServiceProducts;
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.getServiceProductId());
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ServiceProductGroup) obj;
        return this.getServiceProductId() == that.getServiceProductId();
    }







    @Override
    public String toString() {
        return "ServiceProductGroup{" +
                serviceProductGroupType +
                ": '" + this.getName() + "'" +
                '}';
    }


}

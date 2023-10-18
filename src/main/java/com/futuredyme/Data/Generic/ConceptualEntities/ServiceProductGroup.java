package com.futuredyme.Data.Generic.ConceptualEntities;

import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Entity
public class ServiceProductGroup extends ServiceProduct{

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    private ServiceProductGroupType serviceProductGroupType;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "serviceProduct_group_members",
            joinColumns = @JoinColumn(name = "serviceProduct_group_id"),
            inverseJoinColumns = @JoinColumn(name = "serviceProduct_id")
    )
    private Set<ServiceProduct> serviceProductGroupMembers = new HashSet<>();

    public Set<ServiceProduct> getServiceProductGroupMembers() {
        return serviceProductGroupMembers;
    }

    public void setServiceProductGroupMembers(Set<ServiceProduct> serviceProductSet) {
        this.serviceProductGroupMembers = serviceProductSet;
    }

    public boolean addGroupMember(ServiceProduct serviceProduct) {
        return serviceProductGroupMembers.add(serviceProduct);
    }

    public boolean removeGroupMember(ServiceProduct serviceProduct) {
        return serviceProductGroupMembers.remove(serviceProduct);
    }

    public ServiceProductGroupType getServiceProductGroupType() {
        return serviceProductGroupType;
    }

    public void setServiceProductGroupType(ServiceProductGroupType groupType) {
        this.serviceProductGroupType = groupType;
    }

    public ServiceProductGroup(String name, ServiceProductType serviceProductType, ServiceProductGroupType serviceProductGroupType, @NotNull Collection<ServiceProduct> serviceProductGroupMembers) {
        this.setName(name);
        this.serviceProductGroupType = serviceProductGroupType;
        this.serviceProductGroupMembers.addAll(serviceProductGroupMembers);
        this.setServiceProductType(serviceProductType);
    }

    public ServiceProductGroup() {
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
    public String toString() {
        return "ServiceProductGroup{" +
                serviceProductGroupType +
                ": '" + this.getName() + "'" +
                '}';
    }
    
}

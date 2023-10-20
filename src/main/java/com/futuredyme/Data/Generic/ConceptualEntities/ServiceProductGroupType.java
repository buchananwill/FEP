package com.futuredyme.Data.Generic.ConceptualEntities;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
public class ServiceProductGroupType {


    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "serviceProductGroupType")
    Set<ServiceProductGroup> serviceProductGroupsOfType = new HashSet<>();
    @Id
    @GeneratedValue
    private Integer serviceProductGroupTypeId;

    public ServiceProductGroupType() {
    }

    public ServiceProductGroupType(String groupTypeName) {
        setName(groupTypeName);
    }

    public Set<ServiceProductGroup> getServiceProductGroupsOfType() {
        return serviceProductGroupsOfType;
    }

    public void setServiceProductGroupsOfType(Set<ServiceProductGroup> serviceProductGroupsOfType) {
        this.serviceProductGroupsOfType = serviceProductGroupsOfType;
    }

    public Integer getServiceProductGroupTypeId() {
        return serviceProductGroupTypeId;
    }

    public void setServiceProductGroupTypeId(Integer serviceProductGroupTypeId) {
        this.serviceProductGroupTypeId = serviceProductGroupTypeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed service product group type";
    }

    @Override
    public int hashCode() {
        if (serviceProductGroupTypeId != null)
            return Objects.hash(serviceProductGroupTypeId);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductGroupType that)) return false;
        if (serviceProductGroupTypeId != null && that.serviceProductGroupTypeId != null)
            return Objects.equals(serviceProductGroupTypeId, that.serviceProductGroupTypeId);
        else return Objects.equals(name, that.name);
    }

    @Override
    public String toString() {
        return "ServiceProductGroupType{" +
                "'" + name + '\'' +
                '}';
    }
}

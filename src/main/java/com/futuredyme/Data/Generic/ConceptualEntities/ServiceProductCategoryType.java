package com.futuredyme.Data.Generic.ConceptualEntities;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class ServiceProductCategoryType {

    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "serviceProductCategoryType")
    Set<ServiceProductCategory> serviceProductCategoryInstances = new HashSet<>();
    @Id
    @GeneratedValue
    private Integer serviceProductBasisTypeId;

    public ServiceProductCategoryType() {
    }

    public ServiceProductCategoryType(String name) {
        this.name = name;
    }

    public Set<ServiceProductCategory> getServiceProductCategoryInstances() {
        return serviceProductCategoryInstances;
    }

    public void setServiceProductCategoryInstances(Set<ServiceProductCategory> conceptualAssetsOfType) {
        this.serviceProductCategoryInstances = conceptualAssetsOfType;
    }

    public Integer getServiceProductBasisTypeId() {
        return serviceProductBasisTypeId;
    }

    public void setServiceProductBasisTypeId(Integer conceptualAssetTypeId) {
        this.serviceProductBasisTypeId = conceptualAssetTypeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed conceptual asset type";
    }

    @Override
    public int hashCode() {
        if (serviceProductBasisTypeId != null)
            return Objects.hash(serviceProductBasisTypeId);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCategoryType that)) return false;
        if (serviceProductBasisTypeId != null && that.serviceProductBasisTypeId != null)
            return Objects.equals(serviceProductBasisTypeId, that.serviceProductBasisTypeId);
        else return Objects.equals(name, that.name);
    }

    @Override
    public String toString() {
        return "ConceptualAssetType{" +
                "'" + name + '\'' +
                '}';
    }

}

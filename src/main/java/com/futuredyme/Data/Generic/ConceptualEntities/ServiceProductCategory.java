package com.futuredyme.Data.Generic.ConceptualEntities;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class ServiceProductCategory {
    @Id
    @GeneratedValue
    @Column(name = "service_product_basis_id")
    private Long serviceProductBasisId;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private ServiceProductCategoryType serviceProductCategoryType;

    public ServiceProductCategory(String name) {
        this.name = name;

    }

    public ServiceProductCategory(String name, ServiceProductCategoryType serviceProductCategoryType) {
        setName(name);
        this.serviceProductCategoryType = serviceProductCategoryType;
    }

    public ServiceProductCategory() {
    }

    public ServiceProductCategoryType getServiceProductBasisType() {
        return serviceProductCategoryType;
    }

    public void setServiceProductBasisType(ServiceProductCategoryType serviceProductCategoryType) {
        this.serviceProductCategoryType = serviceProductCategoryType;
    }

    public Long getServiceProductBasisId() {
        return serviceProductBasisId;
    }

    public void setServiceProductBasisId(Long subjectId) {
        this.serviceProductBasisId = subjectId;
    }

    public String getName() {
        return name;
    }

    public void setName(String subjectName) {
        this.name = subjectName;
    }

    @Override
    public int hashCode() {
        if (serviceProductBasisId != null) return Objects.hash(serviceProductBasisId);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ServiceProductCategory) obj;
        if (serviceProductBasisId != null && that.serviceProductBasisId != null)
            return serviceProductBasisId.equals(that.serviceProductBasisId);
        else return Objects.equals(this.name, that.name);
    }

    @Override
    public String toString() {
        return "ConceptualAsset{" +
                serviceProductCategoryType +
                ": '" + name + "'" +
                '}';
    }

}

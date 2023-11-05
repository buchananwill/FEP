package com.futuredyme.Data.Generic.Services;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
public final class ServiceProductType {


    String name;

    @Id
    @GeneratedValue
    @Column(name = "service_product_type_id")
    private Long serviceProductTypeId;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "product_basis_id")
    private ServiceProductCategory productCategory;

    public ServiceProductType(ServiceProductCategory productCategory) {
        setProductCategory(productCategory);
    }

    public ServiceProductType() {
    }

    public ServiceProductType(String name, ServiceProductCategory productCategory) {
        setName(name);
        setProductCategory(productCategory);
    }

    public ServiceProductCategory getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(ServiceProductCategory serviceProductCategory) {
        this.productCategory = serviceProductCategory;
    }

    @Override
    public int hashCode() {
        return Objects.hash(productCategory, name);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ServiceProductType) obj;
        return Objects.equals(this.productCategory, that.productCategory) &&
                Objects.equals(this.name, that.name);
    }

    @Override
    public String toString() {
        return productCategory.toString() + " " +  getName();
    }

    public String getName() {
        return name;
    }

    public void setName(String curriculumDescription) {
        this.name = curriculumDescription;
    }

    public Long getServiceProductTypeId() {
        return serviceProductTypeId;
    }

    public void setServiceProductTypeId(Long serviceProductTypeId) {
        this.serviceProductTypeId = serviceProductTypeId;
    }
}

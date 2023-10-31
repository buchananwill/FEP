package com.futuredyme.Data.Generic.ConceptualEntities;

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
    private ServiceProductCategory productBasis;

    public ServiceProductType(ServiceProductCategory productBasis) {
        setProductBasis(productBasis);
    }

    public ServiceProductType() {
    }

    public ServiceProductType(String name, ServiceProductCategory productBasis) {
        setName(name);
        setProductBasis(productBasis);
    }


    public String getName() {
        return name;
    }

    public void setName(String curriculumDescription) {
        this.name = curriculumDescription;
    }

    public ServiceProductCategory getProductBasis() {
        return productBasis;
    }

    public void setProductBasis(ServiceProductCategory serviceProductCategory) {
        this.productBasis = serviceProductCategory;
    }


    @Override
    public int hashCode() {
        return Objects.hash(productBasis, name);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ServiceProductType) obj;
        return Objects.equals(this.productBasis, that.productBasis) &&
                Objects.equals(this.name, that.name);
    }

    @Override
    public String toString() {
        return productBasis.toString() + " " +  getName();
    }

    public Long getServiceProductTypeId() {
        return serviceProductTypeId;
    }

    public void setServiceProductTypeId(Long serviceProductTypeId) {
        this.serviceProductTypeId = serviceProductTypeId;
    }
}

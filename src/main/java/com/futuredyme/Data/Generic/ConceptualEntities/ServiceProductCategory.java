package com.futuredyme.Data.Generic.ConceptualEntities;

import jakarta.persistence.*;

import java.util.Objects;


@Entity
public class ServiceProductCategory {
    @Id
    @GeneratedValue
    @Column(name = "service_product_category_id")
    private Long serviceProductCategoryId;

    @Column(unique = true)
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

    public ServiceProductCategoryType getServiceProductCategoryType() {
        return serviceProductCategoryType;
    }

    public void setServiceProductCategoryType(ServiceProductCategoryType serviceProductCategoryType) {
        this.serviceProductCategoryType = serviceProductCategoryType;
    }

    public Long getServiceProductCategoryId() {
        return serviceProductCategoryId;
    }

    public void setServiceProductCategoryId(Long subjectId) {
        this.serviceProductCategoryId = subjectId;
    }

    public String getName() {
        return name;
    }

    public void setName(String subjectName) {
        this.name = subjectName;
    }

    @Override
    public int hashCode() {
        if (serviceProductCategoryId != null) return Objects.hash(serviceProductCategoryId);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ServiceProductCategory) obj;
        if (serviceProductCategoryId != null && that.serviceProductCategoryId != null)
            return serviceProductCategoryId.equals(that.serviceProductCategoryId);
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

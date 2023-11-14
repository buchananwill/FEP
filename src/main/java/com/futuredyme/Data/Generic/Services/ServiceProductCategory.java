package com.futuredyme.Data.Generic.Services;

import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;


@Entity
public class ServiceProductCategory {
    @Id
    @GeneratedValue
    @Column(name = "service_product_category_id")
    private Long serviceProductCategoryId;

    @NotNull
    @Column(unique = true)
    private String name = "";
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private ServiceProductCategoryType serviceProductCategoryType;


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

    public @NotNull String getName() {
        return name;
    }

    public void setName(@NotNull String name) {
        this.name = name;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getServiceProductCategoryId());
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null) return false;
        if (obj instanceof ServiceProductCategory that) {
            return this.getServiceProductCategoryId().equals(that.getServiceProductCategoryId());
        } else return false;
    }

    @Override
    public String toString() {
        return "ServiceProductCategory{" +
                serviceProductCategoryType +
                ": '" + name + "'" +
                '}';
    }

}

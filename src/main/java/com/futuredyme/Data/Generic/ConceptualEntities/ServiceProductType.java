package com.futuredyme.Data.Generic.ConceptualEntities;

import jakarta.persistence.*;

import java.util.Objects;
@Entity
public class ServiceProductType {

    @ManyToOne
    private ConceptualAsset productBasis;

    @Id
    @GeneratedValue
    @Column(name = "serviceProduct_type_id")
    private Integer serviceProductTypeID;

    @Column(name = "name")
    private String name = "";


    public ServiceProductType() {
    }

    public ServiceProductType(String name) {
        this.name = name;

    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getServiceProductTypeID() {
        return serviceProductTypeID;
    }

    public void setServiceProductTypeID(Integer serviceProductTypeID) {
        this.serviceProductTypeID = serviceProductTypeID;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductType serviceProductType)) return false;
        if (serviceProductTypeID != null && serviceProductType.serviceProductTypeID != null) return Objects.equals(serviceProductTypeID, serviceProductType.serviceProductTypeID);
        else return name.equals(serviceProductType.name);
    }

    @Override
    public int hashCode() {
        if (serviceProductTypeID != null) return Objects.hash(serviceProductTypeID);
        else return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "Type{" +
                "'" + name + '\'' +
                '}';
    }
}

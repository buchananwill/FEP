package com.futuredyme.Data.Generic.ConceptualEntities;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class ServiceProductBasis {
    @Id
    @GeneratedValue
    @Column(name = "service_product_basis_id")
    private Long serviceProductBasisId;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private ServiceProductBasisType serviceProductBasisType;

    public ServiceProductBasis(String name) {
        this.name = name;

    }

    public ServiceProductBasis(String name, ServiceProductBasisType serviceProductBasisType) {
        setName(name);
        this.serviceProductBasisType = serviceProductBasisType;
    }

    public ServiceProductBasis() {
    }

    public ServiceProductBasisType getServiceProductBasisType() {
        return serviceProductBasisType;
    }

    public void setServiceProductBasisType(ServiceProductBasisType serviceProductBasisType) {
        this.serviceProductBasisType = serviceProductBasisType;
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
        var that = (ServiceProductBasis) obj;
        if (serviceProductBasisId != null && that.serviceProductBasisId != null)
            return serviceProductBasisId.equals(that.serviceProductBasisId);
        else return Objects.equals(this.name, that.name);
    }

    @Override
    public String toString() {
        return "ConceptualAsset{" +
                serviceProductBasisType +
                ": '" + name + "'" +
                '}';
    }

}

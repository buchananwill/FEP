package com.futuredyme.Data.Generic.ConceptualEntities;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "service_product_type",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"name", "conceptual_asset_id"})
        }
    )
public final class ServiceProductType {


    String name;

    @Id
    @GeneratedValue
    @Column(name = "service_product_type_id")
    private Long serviceProductTypeId;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "conceptual_asset_id")
    private ConceptualAsset productBasis;

    public ServiceProductType(ConceptualAsset productBasis) {
        setProductBasis(productBasis);
    }

    public ServiceProductType() {
    }

    public ServiceProductType(String lesson, ConceptualAsset productBasis) {
        setName(lesson);
        setProductBasis(productBasis);
    }


    public String getName() {
        return name;
    }

    public void setName(String curriculumDescription) {
        this.name = curriculumDescription;
    }

    public ConceptualAsset getProductBasis() {
        return productBasis;
    }

    public void setProductBasis(ConceptualAsset conceptualAsset) {
        this.productBasis = conceptualAsset;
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
        return productBasis.toString();
    }

    @PrePersist
    private void generateDescription() {
        setName(this.toString());
    }

    public Long getServiceProductTypeId() {
        return serviceProductTypeId;
    }

    public void setServiceProductTypeId(Long serviceProductTypeId) {
        this.serviceProductTypeId = serviceProductTypeId;
    }
}

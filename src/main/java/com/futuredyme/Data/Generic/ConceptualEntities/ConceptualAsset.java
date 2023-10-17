package com.futuredyme.Data.Generic.ConceptualEntities;

import jakarta.persistence.*;

import java.util.Objects;
import java.util.UUID;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class ConceptualAsset {

    @Id
    @GeneratedValue
    private Long conceptualAssetId;

    private String name;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private ConceptualAssetType conceptualAssetType;

    public ConceptualAsset() {
    }

    public ConceptualAsset(String name, ConceptualAssetType conceptualAssetType) {
        this.name = name;
        this.conceptualAssetType = conceptualAssetType;
    }

    public ConceptualAsset(String name) {
        this.name = name;
    }

    public Long getConceptualAssetId() {
        return conceptualAssetId;
    }

    public void setConceptualAssetId(Long conceptualAssetId) {
        this.conceptualAssetId = conceptualAssetId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ConceptualAssetType getConceptualAssetType() {
        return conceptualAssetType;
    }

    public void setConceptualAssetType(ConceptualAssetType conceptualAssetType) {
        this.conceptualAssetType = conceptualAssetType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(conceptualAssetId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ConceptualAsset conceptualAsset)) return false;
        return Objects.equals(conceptualAssetId, conceptualAsset.conceptualAssetId);
    }

    @Override
    public String toString() {
        return "ConceptualAsset{" +
                conceptualAssetType +
                ": '" + name + "'" +
                '}';
    }
}

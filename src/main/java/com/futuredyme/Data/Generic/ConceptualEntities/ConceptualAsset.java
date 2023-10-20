package com.futuredyme.Data.Generic.ConceptualEntities;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class ConceptualAsset {
    @Id
    @GeneratedValue
    @Column(name = "conceptual_asset_id")
    private Long conceptualAssetId;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private ConceptualAssetType conceptualAssetType;

    public ConceptualAsset(String name) {
        this.name = name;

    }

    public ConceptualAsset(String name, ConceptualAssetType conceptualAssetType) {
        this.name = name;
        this.conceptualAssetType = conceptualAssetType;
    }

    public ConceptualAsset() {
    }

    public ConceptualAssetType getConceptualAssetType() {
        return conceptualAssetType;
    }

    public void setConceptualAssetType(ConceptualAssetType conceptualAssetType) {
        this.conceptualAssetType = conceptualAssetType;
    }

    public Long getConceptualAssetId() {
        return conceptualAssetId;
    }

    public void setConceptualAssetId(Long subjectId) {
        this.conceptualAssetId = subjectId;
    }

    public String getName() {
        return name;
    }

    public void setName(String subjectName) {
        this.name = subjectName;
    }

    @Override
    public int hashCode() {
        if (conceptualAssetId != null) return Objects.hash(conceptualAssetId);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ConceptualAsset) obj;
        if (conceptualAssetId != null && that.conceptualAssetId != null)
            return conceptualAssetId.equals(that.conceptualAssetId);
        else return Objects.equals(this.name, that.name);
    }

    @Override
    public String toString() {
        return "ConceptualAsset{" +
                conceptualAssetType +
                ": '" + name + "'" +
                '}';
    }

}

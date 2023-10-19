package com.futuredyme.Data.Generic.ConceptualEntities;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
public class ConceptualAssetType {

    @Id
    @GeneratedValue
    private Integer conceptualAssetTypeId;

    @Column(unique = true)
    String name = "";

    public Set<ConceptualAsset> getConceptualAssetsOfType() {
        return conceptualAssetsOfType;
    }

    public void setConceptualAssetsOfType(Set<ConceptualAsset> conceptualAssetsOfType) {
        this.conceptualAssetsOfType = conceptualAssetsOfType;
    }

    @OneToMany(mappedBy = "conceptualAssetType")
    Set<ConceptualAsset> conceptualAssetsOfType = new HashSet<>();

    public ConceptualAssetType() {
    }

    public ConceptualAssetType(String name) {
        this.name = name;
    }

    public Integer getConceptualAssetTypeId() {
        return conceptualAssetTypeId;
    }

    public void setConceptualAssetTypeId(Integer conceptualAssetTypeId) {
        this.conceptualAssetTypeId = conceptualAssetTypeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed conceptual asset type";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ConceptualAssetType that)) return false;
        if (conceptualAssetTypeId != null && that.conceptualAssetTypeId != null)
            return Objects.equals(conceptualAssetTypeId, that.conceptualAssetTypeId);
        else return Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        if (conceptualAssetTypeId != null)
            return Objects.hash(conceptualAssetTypeId);
        else return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "ConceptualAssetType{" +
                "'" + name + '\'' +
                '}';
    }

}

package com.futuredyme.EntityViews.Asset;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.util.Collection;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "asset_to_work_task_type_classification_set")
public class AssetToWorkTaskTypeClassificationSet {
    @Id
    @Column(name = "id")
    private Long id;

    public Long getId() {
        return id;
    }

    protected AssetToWorkTaskTypeClassificationSet() {
    }

    @OneToMany(mappedBy = "classificationSet")
    private Collection<AssetToWorkTaskTypeClassification> assetToWorkTaskTypeClassifications;



    public Collection<AssetToWorkTaskTypeClassification> getAssetToWorkTaskTypeClassifications() {
        return assetToWorkTaskTypeClassifications;
    }

    public void setAssetToWorkTaskTypeClassifications(Collection<AssetToWorkTaskTypeClassification> assetToWorkTaskTypeClassifications) {
        this.assetToWorkTaskTypeClassifications = assetToWorkTaskTypeClassifications;
    }
}
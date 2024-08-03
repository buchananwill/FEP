package com.futuredyme.EntityViews.Asset;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.util.Collection;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "work_task_type_to_asset_classification_set")
public class WorkTaskTypeToAssetClassificationSet {
    @Id
    @Column(name = "id")
    private Long id;

    @OneToMany(mappedBy = "classificationSet")
    private Collection<WorkTaskTypeToAssetClassification> workTaskTypeToAssetClassifications;

    @OneToMany(mappedBy = "classificationSet")
    private Collection<AssetToWorkTaskTypeToAssetClassificationSet> assetToWorkTaskTypeToAssetClassificationSet;

    protected WorkTaskTypeToAssetClassificationSet() {
    }

    public Long getId() {
        return id;
    }

    public Collection<WorkTaskTypeToAssetClassification> getWorkTaskTypeToAssetClassifications() {
        return workTaskTypeToAssetClassifications;
    }

    public void setWorkTaskTypeToAssetClassifications(Collection<WorkTaskTypeToAssetClassification> workTaskTypeToAssetClassifications) {
        this.workTaskTypeToAssetClassifications = workTaskTypeToAssetClassifications;
    }

    public Collection<AssetToWorkTaskTypeToAssetClassificationSet> getAssetToWorkTaskTypeToAssetClassificationSet() {
        return assetToWorkTaskTypeToAssetClassificationSet;
    }

    public void setAssetToWorkTaskTypeToAssetClassificationSet(Collection<AssetToWorkTaskTypeToAssetClassificationSet> assetToWorkTaskTypeToAssetClassificationSet) {
        this.assetToWorkTaskTypeToAssetClassificationSet = assetToWorkTaskTypeToAssetClassificationSet;
    }
}
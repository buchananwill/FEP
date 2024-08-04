package com.futuredyme.EntityViews.Asset;

import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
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

    @OneToMany(mappedBy = "classificationSet")
    @Fetch(FetchMode.SUBSELECT)
    private Collection<AssetToWorkTaskTypeClassification> assetToWorkTaskTypeClassifications;

    @OneToMany(mappedBy = "assetToWorkTaskTypeClassificationSet")
    @Fetch(FetchMode.SUBSELECT)
    private Collection<WorkTaskTypeToAssetToWorkTaskTypeClassification> workTaskTypeToAssetToWorkTaskTypeClassifications;

    protected AssetToWorkTaskTypeClassificationSet() {
    }

    public Long getId() {
        return id;
    }

    public Collection<AssetToWorkTaskTypeClassification> getAssetToWorkTaskTypeClassifications() {
        return assetToWorkTaskTypeClassifications;
    }

    public void setAssetToWorkTaskTypeClassifications(Collection<AssetToWorkTaskTypeClassification> assetToWorkTaskTypeClassifications) {
        this.assetToWorkTaskTypeClassifications = assetToWorkTaskTypeClassifications;
    }

    public Collection<WorkTaskTypeToAssetToWorkTaskTypeClassification> getWorkTaskTypeToAssetToWorkTaskTypeClassifications() {
        return workTaskTypeToAssetToWorkTaskTypeClassifications;
    }

    public void setWorkTaskTypeToAssetToWorkTaskTypeClassifications(Collection<WorkTaskTypeToAssetToWorkTaskTypeClassification> workTaskTypeToAssetToWorkTaskTypeClassifications) {
        this.workTaskTypeToAssetToWorkTaskTypeClassifications = workTaskTypeToAssetToWorkTaskTypeClassifications;
    }
}
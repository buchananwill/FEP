package com.futuredyme.EntityViews.Asset;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "asset_to_work_task_type_to_asset_classification_set")
public class AssetToWorkTaskTypeToAssetClassificationSet {
    @EmbeddedId
    private AssetToWorkTaskTypeToAssetClassificationSetId id;

    public AssetToWorkTaskTypeToAssetClassificationSetId getId() {
        return id;
    }

    public void setId(AssetToWorkTaskTypeToAssetClassificationSetId id) {
        this.id = id;
    }

    protected AssetToWorkTaskTypeToAssetClassificationSet() {
    }

    //TODO [Reverse Engineering] generate columns from DB
}
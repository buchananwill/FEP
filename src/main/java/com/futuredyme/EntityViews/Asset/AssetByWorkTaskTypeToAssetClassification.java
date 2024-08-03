package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Asset.Asset;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "asset_by_work_task_type_to_asset_classification")
public class AssetByWorkTaskTypeToAssetClassification {

    @EmbeddedId
    private AssetByWorkTaskTypeToAssetClassificationId id;

    public AssetByWorkTaskTypeToAssetClassificationId getId() {
        return id;
    }

    public void setId(AssetByWorkTaskTypeToAssetClassificationId id) {
        this.id = id;
    }

    protected AssetByWorkTaskTypeToAssetClassification() {
    }

    //TODO [Reverse Engineering] generate columns from DB
}
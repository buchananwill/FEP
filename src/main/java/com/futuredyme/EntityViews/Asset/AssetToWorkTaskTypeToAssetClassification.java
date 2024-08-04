package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Asset.Asset;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.util.Objects;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "asset_to_work_task_type_to_asset_classification")
public class AssetToWorkTaskTypeToAssetClassification {
    @EmbeddedId
    private AssetToWorkTaskTypeToAssetClassificationId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("classificationSetId")
    @JoinColumn(name = "classification_set_id")
    private WorkTaskTypeToAssetClassificationSet classificationSet;

    protected AssetToWorkTaskTypeToAssetClassification() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetToWorkTaskTypeToAssetClassification that)) return false;
        return Objects.equals(getId(), that.getId());
    }

    public AssetToWorkTaskTypeToAssetClassificationId getId() {
        return id;
    }

    protected void setId(AssetToWorkTaskTypeToAssetClassificationId id) {
        this.id = id;
    }

    public WorkTaskTypeToAssetClassificationSet getClassificationSet() {
        return classificationSet;
    }

    public Asset getAsset() {
        return getId().getId();
    }
}
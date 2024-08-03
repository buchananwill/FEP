package com.futuredyme.EntityViews.Asset;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.util.Objects;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "asset_to_work_task_type_to_asset_classification_set")
public class AssetToWorkTaskTypeToAssetClassificationSet {
    @EmbeddedId
    private AssetToWorkTaskTypeToAssetClassificationSetId id;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetToWorkTaskTypeToAssetClassificationSet that)) return false;
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("classificationSet")
    @JoinColumn(name = "classification_set_id")
    private WorkTaskTypeToAssetClassificationSet classificationSet;

    public AssetToWorkTaskTypeToAssetClassificationSetId getId() {
        return id;
    }

    protected void setId(AssetToWorkTaskTypeToAssetClassificationSetId id) {
        this.id = id;
    }

    protected AssetToWorkTaskTypeToAssetClassificationSet() {
    }

}
package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Asset.Asset;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "asset_to_work_task_type_classification")
public class AssetToWorkTaskTypeClassification {

    @Id
    @OneToOne
    @JoinColumn(name = "id")
    private Asset asset;

    @ManyToOne
    @JoinColumn(name = "classification_set_id")
    private AssetToWorkTaskTypeClassificationSet classificationSet;

    public Asset getAsset() {
        return asset;
    }

    public Long getClassificationSet() {
        return classificationSet.getId();
    }

    protected AssetToWorkTaskTypeClassification() {
    }
}
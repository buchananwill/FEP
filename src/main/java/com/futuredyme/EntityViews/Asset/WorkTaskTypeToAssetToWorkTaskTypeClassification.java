package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "work_task_type_to_asset_to_work_task_type_classification")
public class WorkTaskTypeToAssetToWorkTaskTypeClassification {
    @EmbeddedId
    private WorkTaskTypeToAssetToWorkTaskTypeClassificationId id;

    @MapsId("classificationSetId")
    @ManyToOne
    @JoinColumn(name = "classification_set_id")
    private AssetToWorkTaskTypeClassificationSet assetToWorkTaskTypeClassificationSet;

    public AssetToWorkTaskTypeClassificationSet getAssetToWorkTaskTypeClassificationSet() {
        return assetToWorkTaskTypeClassificationSet;
    }

    public void setAssetToWorkTaskTypeClassificationSet(AssetToWorkTaskTypeClassificationSet assetToWorkTaskTypeClassificationSet) {
        this.assetToWorkTaskTypeClassificationSet = assetToWorkTaskTypeClassificationSet;
    }

    public WorkTaskTypeToAssetToWorkTaskTypeClassificationId getId() {
        return id;
    }

    public void setId(WorkTaskTypeToAssetToWorkTaskTypeClassificationId id) {
        this.id = id;
    }

    protected WorkTaskTypeToAssetToWorkTaskTypeClassification() {
    }

    public WorkTaskType getWorkTaskType() {
        return getId().getId();
    }
}
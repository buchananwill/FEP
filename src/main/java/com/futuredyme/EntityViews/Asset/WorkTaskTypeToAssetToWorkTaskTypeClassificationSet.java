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
@Table(name = "work_task_type_to_asset_to_work_task_type_classification_set")
public class WorkTaskTypeToAssetToWorkTaskTypeClassificationSet {
    @EmbeddedId
    private WorkTaskTypeToAssetToWorkTaskTypeClassificationSetId id;

    public WorkTaskTypeToAssetToWorkTaskTypeClassificationSetId getId() {
        return id;
    }

    public void setId(WorkTaskTypeToAssetToWorkTaskTypeClassificationSetId id) {
        this.id = id;
    }

    protected WorkTaskTypeToAssetToWorkTaskTypeClassificationSet() {
    }

    //TODO [Reverse Engineering] generate columns from DB
}
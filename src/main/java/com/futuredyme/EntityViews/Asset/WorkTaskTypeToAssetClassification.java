package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "work_task_type_to_asset_classification")
public class WorkTaskTypeToAssetClassification {
    @Id
    @JoinColumn(name = "id")
    @OneToOne
    private WorkTaskType workTaskType;

    @JoinColumn(name = "classification_set_id")
    @ManyToOne
    private WorkTaskTypeToAssetClassificationSet classificationSet;

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public WorkTaskTypeToAssetClassificationSet getClassificationSet() {
        return classificationSet;
    }

    protected WorkTaskTypeToAssetClassification() {
    }
}
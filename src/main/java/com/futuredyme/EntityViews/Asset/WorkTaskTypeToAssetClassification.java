package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Calendar.WorkTaskTypeToAssetClassificationSet;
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
    @Column(name = "id")
    private Long id;

    @Column(name = "asset_subset", length = Integer.MAX_VALUE)
    private String assetSubset;

    @ManyToOne(optional = false)
    @JoinColumn(name = "classification_set_id", nullable = false)
    private WorkTaskTypeToAssetClassificationSet workTaskTypeToAssetClassificationSet;

    @Column
    private Long classificationSetId;

    public WorkTaskTypeToAssetClassificationSet getWorkTaskTypeToAssetClassificationSet() {
        return workTaskTypeToAssetClassificationSet;
    }

    protected void setWorkTaskTypeToAssetClassificationSet(WorkTaskTypeToAssetClassificationSet workTaskTypeToAssetClassificationSet) {
        this.workTaskTypeToAssetClassificationSet = workTaskTypeToAssetClassificationSet;
    }

    public Long getId() {
        return id;
    }

    public String getAssetSubset() {
        return assetSubset;
    }

    public Long getClassificationSetId() {
        return classificationSetId;
    }

    protected WorkTaskTypeToAssetClassification() {
    }
}
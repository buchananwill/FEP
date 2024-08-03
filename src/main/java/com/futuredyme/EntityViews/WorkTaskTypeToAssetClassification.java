package com.futuredyme.EntityViews;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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

    @Column
    private Long classificationSetId;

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
package com.futuredyme.EntityViews.Asset;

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
    @Column(name = "id")
    private Long id;

    @Column(name = "work_task_type_subset", length = Integer.MAX_VALUE)
    private String workTaskTypeSubset;


    public Long getId() {
        return id;
    }

    public String getWorkTaskTypeSubset() {
        return workTaskTypeSubset;
    }


    protected AssetToWorkTaskTypeClassification() {
    }
}
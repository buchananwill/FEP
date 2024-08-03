package com.futuredyme.Entities.Calendar;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "work_task_type_to_asset_classification_set")
public class WorkTaskTypeToAssetClassificationSet {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "asset_subset", length = Integer.MAX_VALUE)
    private String assetSubset;


    public Long getId() {
        return id;
    }

    public String getAssetSubset() {
        return assetSubset;
    }

    protected WorkTaskTypeToAssetClassificationSet() {
    }
}
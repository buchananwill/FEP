package com.futuredyme.Entities.Calendar;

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
@Table(name = "asset_to_work_task_type_classification_set")
public class AssetToWorkTaskTypeClassificationSet {
    @Id
    @Column(name = "id")
    private Long id;



    public Long getId() {
        return id;
    }


    protected AssetToWorkTaskTypeClassificationSet() {
    }
}
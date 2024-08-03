package com.futuredyme.Entities.ReadOnly;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Entity
@Immutable
@Table(name = "work_task_type_to_asset_role_type_suitability_view")
public class WorkTaskTypeToAssetRoleTypeSuitabilityView {
    @EmbeddedId
    private WorkTaskTypeToAssetRoleTypeSuitabilityViewId id;

    @Column(name = "rating")
    private Float rating;

    public WorkTaskTypeToAssetRoleTypeSuitabilityViewId getId() {
        return id;
    }

    public void setId(WorkTaskTypeToAssetRoleTypeSuitabilityViewId id) {
        this.id = id;
    }

    public Float getRating() {
        return rating;
    }

    protected WorkTaskTypeToAssetRoleTypeSuitabilityView() {
    }
}
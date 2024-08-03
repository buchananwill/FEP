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
@Table(name = "work_task_type_to_provider_role_type_suitability_view")
public class WorkTaskTypeToProviderRoleTypeSuitabilityView {
    @EmbeddedId
    private WorkTaskTypeToProviderRoleTypeSuitabilityViewId id;

    @Column(name = "rating")
    private Float rating;

    public WorkTaskTypeToProviderRoleTypeSuitabilityViewId getId() {
        return id;
    }

    public void setId(WorkTaskTypeToProviderRoleTypeSuitabilityViewId id) {
        this.id = id;
    }

    public Float getRating() {
        return rating;
    }

    protected WorkTaskTypeToProviderRoleTypeSuitabilityView() {
    }
}
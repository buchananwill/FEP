package com.futuredyme.Entities.ReadOnly;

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
@Table(name = "work_task_to_resource_view")
public class WorkTaskToResourceView {
    @Id
    @Column(name = "work_task_type_id")
    private Long workTaskTypeId;

    @Column(name = "provider_role_type_id")
    private Long providerRoleTypeId;

    @Column(name = "asset_role_type_id")
    private Long assetRoleTypeId;

    @Column(name = "number_required")
    private Integer numberRequired;

    public Long getWorkTaskTypeId() {
        return workTaskTypeId;
    }

    public Long getProviderRoleTypeId() {
        return providerRoleTypeId;
    }

    public Long getAssetRoleTypeId() {
        return assetRoleTypeId;
    }

    public Integer getNumberRequired() {
        return numberRequired;
    }

    protected WorkTaskToResourceView() {
    }
}
package com.futuredyme.Entities.ReadOnly;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class WorkTaskTypeToAssetRoleTypeSuitabilityViewId implements Serializable {
    private static final long serialVersionUID = 5282866880927940664L;
    @Column(name = "work_task_type_id")
    private Long workTaskTypeId;

    @Column(name = "asset_id")
    private Long assetId;

    @Column(name = "asset_role_type_id")
    private Long assetRoleTypeId;

    public Long getWorkTaskTypeId() {
        return workTaskTypeId;
    }

    public Long getAssetId() {
        return assetId;
    }

    public Long getAssetRoleTypeId() {
        return assetRoleTypeId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        WorkTaskTypeToAssetRoleTypeSuitabilityViewId entity = (WorkTaskTypeToAssetRoleTypeSuitabilityViewId) o;
        return Objects.equals(this.workTaskTypeId, entity.workTaskTypeId) &&
                Objects.equals(this.assetId, entity.assetId) &&
                Objects.equals(this.assetRoleTypeId, entity.assetRoleTypeId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(workTaskTypeId, assetId, assetRoleTypeId);
    }

}
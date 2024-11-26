package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.EntityViews.ResourceRoleSuitability;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "relevant_asset_role_suitabilities")
public class RelevantAssetRoleSuitability implements ResourceRoleSuitability<AssetRole> {
    @EmbeddedId
    private RelevantAssetRoleSuitabilityId id;

    @Column(name = "work_task_type_id")
    private Long workTaskTypeId;

    @Formula("""
            (SELECT wttai.work_task_type_index FROM work_task_type_area_index wttai
            where wttai.id = work_task_type_id)
            """)
    private Integer workTaskTypeIndex;


    @Column(name = "asset_role_type_id")
    private Long assetRoleTypeId;

    @Override
    public Long getBaseResourceId() {
        return getId().getAssetId();
    }

    @Override
    public Long getResourceRequirementItemId() {
        return getId().getResourceRequirementItemId();
    }

    @Override
    public Long getRoleTypeId() {
        return getAssetRoleTypeId();
    }
}
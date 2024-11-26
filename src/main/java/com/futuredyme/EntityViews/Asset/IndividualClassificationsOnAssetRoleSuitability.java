package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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
@Table(name = "individual_classifications_on_asset_role_suitability")
public class IndividualClassificationsOnAssetRoleSuitability implements LongIdentifiable, ResourceRequirementItemWithClassification<AssetRole> {
    @Id
    @Column(name = "resource_requirement_item_id")
    private Long resourceRequirementItemId;

    @Column(name = "work_task_type_id")
    private Long workTaskTypeId;

    @Formula("""
            (SELECT wttai.work_task_type_index FROM work_task_type_area_index wttai
            where wttai.id = work_task_type_id)
            """)
    private Integer workTaskTypeIndex;

    @Column(name = "asset_role_type_id")
    private Long assetRoleTypeId;

    @Column(name = "asset_subset", length = Integer.MAX_VALUE)
    private String assetSubset;

    @Column(name = "classification_set_id")
    private Long classificationSetId;

    @Column(name = "available_asset_count")
    private Long availableAssetCount;

    @Override
    public Long getId() {
        return resourceRequirementItemId;
    }

    @Override
    public Long getResourceRoleTypeId() {
        return getAssetRoleTypeId();
    }
}
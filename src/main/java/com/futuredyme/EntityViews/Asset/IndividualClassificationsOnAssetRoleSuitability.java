package com.futuredyme.EntityViews.Asset;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.EntityViews.Party.ResourceRequirementItemWithoutIndex;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import com.futuredyme.Utils.Maths;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.Immutable;

import java.util.List;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "individual_classifications_on_asset_role_suitability")
public class IndividualClassificationsOnAssetRoleSuitability implements LongIdentifiable, ResourceRequirementItemWithoutIndex {
    @Id
    @Column(name = "resource_requirement_item_id")
    private Long resourceRequirementItemId;

    @Column(name = "work_task_type_id")
    private Long workTaskTypeId;

    @Column(name = "asset_role_type_id")
    private Long assetRoleTypeId;

    @Column(name = "asset_subset", length = Integer.MAX_VALUE)
    private String assetSubset;

    @Override
    public Long getId() {
        return resourceRequirementItemId;
    }

    @Override
    public List<Long> getBaseEntitySubsetIdList() {
        return Maths.getLongList(assetSubset);
    }

    @Override
    public Long getResourceRoleTypeId() {
        return assetRoleTypeId;
    }


}
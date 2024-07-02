package com.futuredyme.Entities.Roles.Asset;

import com.futuredyme.Dto.Generic.Tertiary.AssetRoleWorkTaskSuitabilityDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.RatingEntity;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TriIntersectionEntityRead;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

import static com.futuredyme.ServiceLayers.V2.Services.AbstractTriIntersectionService._16_BIT_RANGE;
import static com.futuredyme.ServiceLayers.V2.Services.AbstractTriIntersectionService._32_BIT_RANGE;


/**
 * Describes the suitability of a given asset to perform a given role type within a given task type.
 * */
@Entity
@Table(name = "asset_role_work_task_suitability", uniqueConstraints = {
        @UniqueConstraint(name = "uc_asset_role_type_work_task_type_suitability", columnNames = {"asset_role_type_id", "work_task_type_id", "asset_id"})
})
@Audited
public class AssetRoleTypeWorkTaskTypeSuitability implements
        SelfSerializing<AssetRoleTypeWorkTaskTypeSuitability, AssetRoleWorkTaskSuitabilityDto, Long>,
        TriIntersectionEntityRead<Asset, WorkTaskType, AssetRoleType>,
        RatingEntity,
        IdSettable<Long>
{
    @Id
    @Column(name = "id", nullable = false)
    private Long id;
    @Column(name = "suitability_rating", nullable = false)
    private Float rating = 1F;
    @ManyToOne(optional = false)
    @JoinColumn(name = "asset_role_type_id", nullable = false)
    private AssetRoleType assetRoleType;
    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    private WorkTaskType workTaskType;
    @ManyToOne(optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    protected AssetRoleTypeWorkTaskTypeSuitability() {
    }

    public AssetRoleTypeWorkTaskTypeSuitability(@NotNull Asset asset, @NotNull AssetRoleType assetRoleType, @NotNull WorkTaskType workTaskType) {
        this.assetRoleType = assetRoleType;
        this.workTaskType = workTaskType;
        this.asset = asset;
        this.id = asset.getId() * _32_BIT_RANGE + assetRoleType.getId() * _16_BIT_RANGE + workTaskType.getId();
        assetRoleType.getAssetRoleWorkTaskSuitabilities().add(this);
        workTaskType.getAssetRoleTypeWorkTaskTypeSuitabilities().add(this);
        asset.getAssetRoleTypeWorkTaskTypeSuitabilities().add(this);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetRoleTypeWorkTaskTypeSuitability that)) return false;
        return Objects.equals(id, that.getId());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Float getRating() {
        return rating;
    }

    public void setRating(Float rating) {
        this.rating = rating;
    }

    @Override
    public AssetRoleWorkTaskSuitabilityDto convertToDto() {
        return AssetRoleWorkTaskSuitabilityDto.extract(this);
    }

    @Override
    public Asset getEntityA() {
        return getAsset();
    }

    public Asset getAsset() {
        return asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    @Override
    public WorkTaskType getEntityB() {
        return getWorkTaskType();
    }

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public void setWorkTaskType(WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
    }

    @Override
    public AssetRoleType getEntityC() {
        return getAssetRoleType();
    }

    public AssetRoleType getAssetRoleType() {
        return assetRoleType;
    }

    public void setAssetRoleType(AssetRoleType assetRoleType) {
        this.assetRoleType = assetRoleType;
    }
}
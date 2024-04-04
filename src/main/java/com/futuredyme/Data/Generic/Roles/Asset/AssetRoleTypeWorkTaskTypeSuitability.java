package com.futuredyme.Data.Generic.Roles.Asset;

import com.futuredyme.Data.Generic.Interfaces.RatingEntity;
import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.Interfaces.TriIntersectionEntityRead;
import com.futuredyme.Data.Generic.Physical.Asset.Asset;
import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.AssetRoleWorkTaskSuitabilityDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.Objects;


/**
 * Describes the suitability of a given asset to perform a given role type within a given task type.
 * */
@Entity
@Table(name = "asset_role_work_task_suitability")
@Audited
public class AssetRoleTypeWorkTaskTypeSuitability implements
        SelfSerializing<AssetRoleTypeWorkTaskTypeSuitability, AssetRoleWorkTaskSuitabilityDto, Long>,
        TriIntersectionEntityRead<Asset, WorkTaskType, AssetRoleType>,
        RatingEntity
{
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetRoleTypeWorkTaskTypeSuitability that)) return false;
        return Objects.equals(id, that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Column(name = "suitability_rating", nullable = false)
    private Float rating = 0F;

    @ManyToOne(optional = false)
    @JoinColumn(name = "asset_role_type_id", nullable = false)
    private AssetRoleType assetRoleType;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    private WorkTaskType workTaskType;

    @ManyToOne(optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    public Float getRating() {
        return rating;
    }

    public void setRating(Float rating) {
        this.rating = rating;
    }

    public Asset getAsset() {
        return asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    protected AssetRoleTypeWorkTaskTypeSuitability() {
    }

    public AssetRoleTypeWorkTaskTypeSuitability(Asset asset, AssetRoleType assetRoleType, WorkTaskType workTaskType) {
        this.assetRoleType = assetRoleType;
        this.workTaskType = workTaskType;
        this.asset = asset;
        assetRoleType.getAssetRoleWorkTaskSuitabilities().add(this);
        workTaskType.getAssetRoleTypeWorkTaskTypeSuitabilities().add(this);
        asset.getAssetRoleWorkTaskSuitabilities().add(this);
    }

    public WorkTaskType getWorkTaskType() {
        return workTaskType;
    }

    public void setWorkTaskType(WorkTaskType workTaskType) {
        this.workTaskType = workTaskType;
    }

    public AssetRoleType getAssetRoleType() {
        return assetRoleType;
    }

    public void setAssetRoleType(AssetRoleType assetRoleType) {
        this.assetRoleType = assetRoleType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public AssetRoleWorkTaskSuitabilityDto convertToDto() {
        return AssetRoleWorkTaskSuitabilityDto.extract(this);
    }

    @Override
    public Asset getEntityA() {
        return getAsset();
    }

    @Override
    public WorkTaskType getEntityB() {
        return getWorkTaskType();
    }

    @Override
    public AssetRoleType getEntityC() {
        return getAssetRoleType();
    }
}
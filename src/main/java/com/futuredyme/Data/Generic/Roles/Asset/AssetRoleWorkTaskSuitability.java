package com.futuredyme.Data.Generic.Roles.Asset;

import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.Physical.Asset.Asset;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.ServiceLayers.Dto.Generic.AssetRoleWorkTaskSuitabilityDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.Objects;

@Entity
@Table(name = "asset_role_work_task_suitability")
@Audited
public class AssetRoleWorkTaskSuitability implements SelfSerializing<AssetRoleWorkTaskSuitability, AssetRoleWorkTaskSuitabilityDto> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetRoleWorkTaskSuitability that)) return false;
        return Objects.equals(id, that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Column(name = "suitability_rating", nullable = false)
    private Float suitabilityRating = 0F;

    @ManyToOne(optional = false)
    @JoinColumn(name = "asset_role_type_id", nullable = false)
    private AssetRoleType assetRoleType;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_task_type_id", nullable = false)
    private WorkTaskType workTaskType;

    @ManyToOne(optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    public Float getSuitabilityRating() {
        return suitabilityRating;
    }

    public void setSuitabilityRating(Float suitabilityRating) {
        this.suitabilityRating = suitabilityRating;
    }

    public Asset getAsset() {
        return asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    protected AssetRoleWorkTaskSuitability() {
    }

    public AssetRoleWorkTaskSuitability(AssetRoleType assetRoleType, WorkTaskType workTaskType, Asset asset) {
        this.assetRoleType = assetRoleType;
        this.workTaskType = workTaskType;
        this.asset = asset;
        assetRoleType.getAssetRoleWorkTaskSuitabilities().add(this);
        workTaskType.getAssetRoleWorkTaskSuitabilities().add(this);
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
}
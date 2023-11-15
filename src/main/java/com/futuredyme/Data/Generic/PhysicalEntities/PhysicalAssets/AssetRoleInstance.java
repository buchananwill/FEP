package com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets;

import jakarta.persistence.*;

import java.util.Objects;
import java.util.Set;
@Entity
public class AssetRoleInstance {

    @ManyToOne
    private Asset asset; // The assets associated with this role.
    private String assetRoleName; // The role this asset is playing.
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private AssetRoleType assetRoleType;
    @Id
    @GeneratedValue
    private Long assetRoleId;

    public AssetRoleInstance(Asset asset, String assetRoleName, AssetRoleType assetRoleType) {
        this.asset = asset;
        this.assetRoleName = assetRoleName;
        this.assetRoleType = assetRoleType;
    }

    public AssetRoleInstance() {
    }

    public Asset getAsset() {
        return asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    public String getAssetRoleName() {
        return assetRoleName;
    }

    public void setAssetRoleName(String assetRoleName) {
        this.assetRoleName = assetRoleName;
    }

    public AssetRoleType getAssetRoleType() {
        return assetRoleType;
    }

    public void setAssetRoleType(AssetRoleType assetRoleType) {
        this.assetRoleType = assetRoleType;
    }

    public Long getAssetRoleId() {
        return assetRoleId;
    }

    public void setAssetRoleId(Long assetRoleId) {
        this.assetRoleId = assetRoleId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(assetRoleId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetRoleInstance assetRoleInstance)) return false;
        return Objects.equals(assetRoleId, assetRoleInstance.getAssetRoleId());
    }

}

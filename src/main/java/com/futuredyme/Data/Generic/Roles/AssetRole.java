package com.futuredyme.Data.Generic.Roles;

import com.futuredyme.Data.Generic.Physical.Asset.Asset;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "asset_role")
public class AssetRole {

    @ManyToOne
    private Asset asset; // The assets associated with this role.
    private String name; // The role this asset is playing.
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private AssetRoleType assetRoleType;
    @Id
    @GeneratedValue
    private Integer id;

    public AssetRole(Asset asset, String name, AssetRoleType assetRoleType) {
        this.asset = asset;
        this.name = name;
        this.assetRoleType = assetRoleType;
    }

    public AssetRole() {
    }

    public Asset getAsset() {
        return asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AssetRoleType getAssetRoleType() {
        return assetRoleType;
    }

    public void setAssetRoleType(AssetRoleType assetRoleType) {
        this.assetRoleType = assetRoleType;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetRole assetRole)) return false;
        return Objects.equals(id, assetRole.getId());
    }

}

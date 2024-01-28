package com.futuredyme.Generic.Data.Roles;

import com.futuredyme.Generic.Data.Resources.Asset;
import com.futuredyme.Generic.MetaData.Types.AssetRoleType;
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
    private Long id;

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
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

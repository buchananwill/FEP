package com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets;

import jakarta.persistence.*;

import java.util.Objects;
import java.util.Set;
@Entity
public class AssetRole {

    @ManyToMany
    private Set<Asset> asset; // The assets associated with this role.


    private String assetRoleName; // The role this asset is playing.

    @ManyToOne
    private AssetRoleType assetRoleType;

    @Id
    @GeneratedValue
    private Long assetRoleId;

    public AssetRole(Set<Asset> asset, String assetRoleName, AssetRoleType assetRoleType) {
        this.asset = asset;
        this.assetRoleName = assetRoleName;
        this.assetRoleType = assetRoleType;
    }

    public AssetRole() {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetRole assetRole)) return false;
        return Objects.equals(assetRoleId, assetRole.assetRoleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(assetRoleId);
    }

}

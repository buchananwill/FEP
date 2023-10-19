package com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
public class AssetRoleType {


    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "assetRoleType")
    Set<AssetRole> assetRolesOfType = new HashSet<>();
    @Id
    @GeneratedValue
    private Integer assetRoleTypeId;

    public AssetRoleType() {
    }

    public AssetRoleType(String name) {
        this.name = name;
    }

    public Set<AssetRole> getAssetRolesOfType() {
        return assetRolesOfType;
    }

    public void setAssetRolesOfType(Set<AssetRole> assetRolesOfType) {
        this.assetRolesOfType = assetRolesOfType;
    }

    public Integer getAssetRoleTypeId() {
        return assetRoleTypeId;
    }

    public void setAssetRoleTypeId(Integer assetRoleTypeId) {
        this.assetRoleTypeId = assetRoleTypeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed role type";
    }

    @Override
    public int hashCode() {
        if (assetRoleTypeId != null)
            return Objects.hash(assetRoleTypeId);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetRoleType that)) return false;
        if (assetRoleTypeId != null && that.assetRoleTypeId != null)
            return Objects.equals(assetRoleTypeId, that.assetRoleTypeId);
        else return Objects.equals(name, that.name);
    }

    @Override
    public String toString() {
        return "AssetRoleType{" +
                "'" + name + '\'' +
                '}';
    }
    
}

package com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
public class AssetRoleType {


    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "assetRoleType", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    Set<AssetRoleInstance> assetRoleTypeInstances = new HashSet<>();
    @Id
    @GeneratedValue
    private Integer assetRoleTypeId;

    public AssetRoleType() {
    }

    public AssetRoleType(String name) {
        this.name = name;
    }

    public Set<AssetRoleInstance> getAssetRolesOfType() {
        return assetRoleTypeInstances;
    }

    public void setAssetRolesOfType(Set<AssetRoleInstance> assetRolesOfTypeInstance) {
        this.assetRoleTypeInstances = assetRolesOfTypeInstance;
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
        if (assetRoleTypeId != null && that.getAssetRoleTypeId() != null)
            return Objects.equals(assetRoleTypeId, that.getAssetRoleTypeId());
        else return Objects.equals(name, that.getName());
    }

    @Override
    public String toString() {
        return "AssetRoleType{" +
                "'" + name + '\'' +
                '}';
    }
    
}

package com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
public class AssetGroupType {

    @Id
    @GeneratedValue
    private Integer assetGroupTypeId;

    @Column(unique = true)
    String name = "";

    public Set<AssetGroup> getAssetGroupsOfType() {
        return assetGroupsOfType;
    }

    public void setAssetGroupsOfType(Set<AssetGroup> assetGroupsOfType) {
        this.assetGroupsOfType = assetGroupsOfType;
    }

    @OneToMany(mappedBy = "assetGroupType")
    Set<AssetGroup> assetGroupsOfType = new HashSet<>();

    public AssetGroupType() {
    }

    public AssetGroupType(String name) {
        this.name = name;
    }

    public Integer getAssetGroupTypeId() {
        return assetGroupTypeId;
    }

    public void setAssetGroupTypeId(Integer assetGroupTypeId) {
        this.assetGroupTypeId = assetGroupTypeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed asset group type";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetGroupType that)) return false;
        if (assetGroupTypeId != null && that.getAssetGroupTypeId() != null)
            return Objects.equals(assetGroupTypeId, that.getAssetGroupTypeId());
        else return Objects.equals(name, that.getName());
    }

    @Override
    public int hashCode() {
        if (assetGroupTypeId != null)
            return Objects.hash(assetGroupTypeId);
        else return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "AssetGroupType{" +
                "'" + name + '\'' +
                '}';
    }
}

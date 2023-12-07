package com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "asset_group_type")
public class AssetGroupType {

    @Id
    @GeneratedValue
    private Integer id;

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

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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
        if (id != null && that.getId() != null)
            return Objects.equals(id, that.getId());
        else return Objects.equals(name, that.getName());
    }

    @Override
    public int hashCode() {
        if (id != null)
            return Objects.hash(id);
        else return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "AssetGroupType{" +
                "'" + name + '\'' +
                '}';
    }
}

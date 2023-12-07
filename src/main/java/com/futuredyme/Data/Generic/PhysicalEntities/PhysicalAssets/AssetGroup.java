package com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets;

import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
@Entity
@Table(name = "asset_group")
public class AssetGroup extends Asset{

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private AssetGroupType assetGroupType;

    // Todo: add intersection  entity for this relationship.
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinTable(
            name = "asset_group_members",
            joinColumns = @JoinColumn(name = "asset_group_id"),
            inverseJoinColumns = @JoinColumn(name = "asset_id")
    )
    private Set<Asset> assetGroupMembers = new HashSet<>();

    public Set<Asset> getAssetGroupMembers() {
        return assetGroupMembers;
    }

    public void setAssetGroupMembers(Set<Asset> assetSet) {
        this.assetGroupMembers = assetSet;
    }

    public boolean addGroupMember(Asset asset) {
        return assetGroupMembers.add(asset);
    }

    public boolean removeGroupMember(Asset asset) {
        return assetGroupMembers.remove(asset);
    }

    public AssetGroupType getAssetGroupType() {
        return assetGroupType;
    }

    public void setAssetGroupType(AssetGroupType groupType) {
        this.assetGroupType = groupType;
    }

    public AssetGroup(String name, AssetType assetType, AssetGroupType assetGroupType, @NotNull Collection<Asset> assetGroupMembers) {
        this.setName(name);
        this.assetGroupType = assetGroupType;
        this.assetGroupMembers.addAll(assetGroupMembers);
        this.setAssetType(assetType);
    }

    public AssetGroup() {
    }

    public Set<Asset> getFlattenedAssetSet() {
        Set<Asset> flattenedAssets = new HashSet<>();
        flattenedAssets.add(this);
        for (Asset assetGroupMember : assetGroupMembers) {
            if (assetGroupMember instanceof AssetGroup nestedGroup) {
                flattenedAssets.addAll(nestedGroup.getFlattenedAssetSet());
            } else flattenedAssets.add(assetGroupMember);
        }
        return flattenedAssets;
    }

    @Override
    public String toString() {
        return "AssetGroup{" +
                assetGroupType +
                ": '" + this.getName() + "'" +
                '}';
    }
}

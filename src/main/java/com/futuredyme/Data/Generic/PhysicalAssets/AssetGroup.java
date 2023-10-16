package com.futuredyme.Data.Generic.PhysicalAssets;

import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
@Entity
public class AssetGroup extends Asset{

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    private AssetGroupType groupType;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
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

    public AssetGroupType getGroupType() {
        return groupType;
    }

    public void setGroupType(AssetGroupType groupType) {
        this.groupType = groupType;
    }

    public AssetGroup(String name, AssetType assetType, AssetGroupType groupType, @NotNull Collection<Asset> assetGroupMembers) {
        this.setName(name);
        this.groupType = groupType;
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
                groupType +
                ": '" + this.getName() + "'" +
                '}';
    }
}

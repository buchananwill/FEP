package com.futuredyme.Generic.Data.Resources;

import com.futuredyme.Generic.MetaData.Relationships.AssetComposition;
import com.futuredyme.Generic.MetaData.Types.AssetType;
import com.futuredyme.Generic.Data.Party.Party;
import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "asset")
@Inheritance(strategy = InheritanceType.JOINED)
public class Asset {

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private AssetType assetType;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private Party owner;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "reference_location_asset_id")
    private Asset referenceLocationAsset;

    public Party getOwner() {
        return owner;
    }

    public void setOwner(Party owner) {
        this.owner = owner;
    }

    public Asset() {
    }

    public Asset(String name, AssetType assetType, Party owner) {
        this.name = name;
        this.assetType = assetType;
        this.owner = owner;
    }

    public Asset(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AssetType getAssetType() {
        return assetType;
    }

    public void setAssetType(AssetType assetType) {
        this.assetType = assetType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Asset asset)) return false;
        return Objects.equals(id, asset.getId());
    }

    @Override
    public String toString() {
        return "Asset{" +
                assetType +
                ": '" + name + "'" +
                '}';
    }

    @OneToMany(mappedBy = "parentAsset")
    private Collection<AssetComposition> assetCompositionAsParent;

    public Collection<AssetComposition> getAssetRelationshipAsParent() {
        return assetCompositionAsParent;
    }

    public void setAssetRelationshipAsParent(Collection<AssetComposition> assetCompositionAsParent) {
        this.assetCompositionAsParent = assetCompositionAsParent;
    }

    @OneToMany(mappedBy = "childAsset")
    private Collection<AssetComposition> assetCompositionAsChild;

    public Asset getReferenceLocationAsset() {
        return referenceLocationAsset;
    }

    public void setReferenceLocationAsset(Asset referenceLocationAsset) {
        this.referenceLocationAsset = referenceLocationAsset;
    }


    public Collection<AssetComposition> getAssetRelationshipAsChild() {
        return assetCompositionAsChild;
    }

    public void setAssetRelationshipAsChild(Collection<AssetComposition> assetCompositionAsChild) {
        this.assetCompositionAsChild = assetCompositionAsChild;
    }


    @OneToMany(mappedBy = "referenceLocationAsset")
    private Collection<Asset> co_locatedAssets;

    public Collection<Asset> getCo_locatedAssets() {
        return co_locatedAssets;
    }

    public void setCo_locatedAssets(Collection<Asset> co_locatedAssets) {
        this.co_locatedAssets = co_locatedAssets;
    }

    public Collection<Asset> getFlattenedAssetSet() {
        HashSet<Asset> assets = new HashSet<>(Collections.singleton(this));
        co_locatedAssets.stream().map(Asset::getFlattenedAssetSet).flatMap(Collection::stream).forEach(assets::add);
        return assets;
    }
}

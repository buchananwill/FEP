package com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets;

import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "asset")
@Inheritance(strategy = InheritanceType.JOINED)
public class Asset {

    @Id
    @GeneratedValue
    private Integer id;

    private String name;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private AssetType assetType;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private Party owner;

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
}

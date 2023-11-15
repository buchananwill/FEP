package com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * All fields are intended to be immutable after the object is initially constructed (see equals and hashcode).
 * */
@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"name", "is_moveable", "is_consumable"})})
public class AssetType {

    @Id
    @GeneratedValue
    @Column(name = "asset_type_id")
    private Integer assetTypeID;

    @Column(name = "name")
    private String name = "";

    @Column(name = "is_moveable")
    private boolean isMoveable = true;

    @Column(name = "is_consumable")
    private boolean isConsumable = false;

    @ManyToOne
    private AssetType parentType = null;

    @OneToMany(mappedBy = "parentType")
    private Set<AssetType> childTypes = new HashSet<>();



    public AssetType() {
    }

    public AssetType(String name, Boolean isMoveable, Boolean isConsumable, AssetType parentType) {
        this.name = name;
        this.isMoveable = isMoveable;
        this.isConsumable = isConsumable;
        this.parentType = parentType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getAssetTypeID() {
        return assetTypeID;
    }

    public void setAssetTypeID(Integer assetTypeID) {
        this.assetTypeID = assetTypeID;
    }

    public Boolean getMoveable() {
        return isMoveable;
    }

    public void setMoveable(Boolean moveable) {
        isMoveable = moveable;
    }

    public Boolean getConsumable() {
        return isConsumable;
    }

    public void setConsumable(Boolean consumable) {
        isConsumable = consumable;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetType assetType)) return false;
        if (assetTypeID != null && assetType.assetTypeID != null) return Objects.equals(assetTypeID, assetType.getAssetTypeID());
        else return (name.equals(assetType.getName()) && isMoveable == assetType.getMoveable() && isConsumable == assetType.getConsumable());
    }

    @Override
    public int hashCode() {
        if (assetTypeID != null) return Objects.hash(assetTypeID);
        else return Objects.hash(name, isMoveable, isConsumable);

    }

    @Override
    public String toString() {
        return "Type{" +
                "'" + name + '\'' +
                '}';
    }
}

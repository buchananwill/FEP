package com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets;

import jakarta.annotation.Nullable;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * All fields are intended to be immutable after the object is initially constructed (see equals and hashcode).
 * */
@Entity
@Table(name = "asset_type", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"name", "is_moveable", "is_consumable"})
})
public class AssetType {

    @Id
    @GeneratedValue
    private Integer id;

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

    public AssetType(String name, Boolean isMoveable, Boolean isConsumable, @Nullable AssetType parentType) {
        this.name = name;
        this.isMoveable = isMoveable;
        this.isConsumable = isConsumable;
        this.parentType = parentType == null ? this : parentType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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
        if (id != null && assetType.id != null) return Objects.equals(id, assetType.getId());
        else return (name.equals(assetType.getName()) && isMoveable == assetType.getMoveable() && isConsumable == assetType.getConsumable());
    }

    @Override
    public int hashCode() {
        if (id != null) return Objects.hash(id);
        else return Objects.hash(name, isMoveable, isConsumable);

    }

    @Override
    public String toString() {
        return "Type{" +
                "'" + name + '\'' +
                '}';
    }
}

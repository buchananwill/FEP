package com.futuredyme.Generic.MetaData.Types;

import com.futuredyme.Generic.MetaData.Closures.AssetTypeInheritance;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.LinkedHashSet;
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
    private Long id;

    @Column(name = "name")
    private String name = "";

    @Column(name = "is_moveable")
    private boolean isMoveable = true;

    @ManyToOne
    private AssetType parentType = null;

    @OneToMany(mappedBy = "parentType")
    private Set<AssetType> childTypes = new HashSet<>();

    @OneToMany(mappedBy = "parentAssetType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AssetTypeInheritance> assetTypeInheritors = new LinkedHashSet<>();

    @OneToMany(mappedBy = "parentAssetType", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, orphanRemoval = true)
    private Set<AssetTypeInheritance> assetTypeParents = new LinkedHashSet<>();

    @OneToMany(mappedBy = "assetType", orphanRemoval = true)
    private Set<AssetTypeFunction> assetTypeFunctions = new LinkedHashSet<>();

    public Set<AssetTypeFunction> getAssetTypeFunctions() {
        return assetTypeFunctions;
    }

    public void setAssetTypeFunctions(Set<AssetTypeFunction> assetTypeFunctions) {
        this.assetTypeFunctions = assetTypeFunctions;
    }

    public Set<AssetTypeInheritance> getAssetTypeParents() {
        return assetTypeParents;
    }

    public void setAssetTypeParents(Set<AssetTypeInheritance> assetTypeParents) {
        this.assetTypeParents = assetTypeParents;
    }

    public Set<AssetTypeInheritance> getAssetTypeInheritors() {
        return assetTypeInheritors;
    }

    public void setAssetTypeInheritors(Set<AssetTypeInheritance> assetTypeInheritors) {
        this.assetTypeInheritors = assetTypeInheritors;
    }


    public AssetType() {
    }

    public AssetType(String name, Boolean isMoveable, @Nullable AssetType parentType) {
        this.name = name;
        this.isMoveable = isMoveable;
        this.parentType = parentType == null ? this : parentType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Boolean getMoveable() {
        return isMoveable;
    }

    public void setMoveable(Boolean moveable) {
        isMoveable = moveable;
    }



    public void setConsumable(Boolean consumable) {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetType assetType)) return false;
        if (id != null && assetType.id != null) return Objects.equals(id, assetType.getId());
        else return (name.equals(assetType.getName()) && isMoveable == assetType.getMoveable() );
    }

    @Override
    public int hashCode() {
        if (id != null) return Objects.hash(id);
        else return Objects.hash(name, isMoveable);

    }

    @Override
    public String toString() {
        return "Type{" +
                "'" + name + '\'' +
                '}';
    }
}

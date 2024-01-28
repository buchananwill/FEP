package com.futuredyme.Generic.MetaData.Closures;

import com.futuredyme.Generic.MetaData.Types.AssetType;
import jakarta.persistence.*;

@Entity
@Table(name = "AssetTypeInheritance", uniqueConstraints = {
        @UniqueConstraint(name = "uc_asset_type_inheritance_single_parent", columnNames = {"asset_type_child_id", "depth"}),
        @UniqueConstraint(name = "uc_asset_type_inheritance_parent_child", columnNames = {"parent_asset_type_id", "asset_type_child_id"})
})

public class AssetTypeInheritance {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "parent_asset_type_id")
    private AssetType parentAssetType;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "asset_type_child_id", nullable = false)
    private AssetType childAssetType;

    @Column(name = "depth", nullable = false)
    private Integer depth;

    public Integer getDepth() {
        return depth;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public Long getId() {
        return id;
    }

    public AssetType getChildAssetType() {
        return childAssetType;
    }

    public void setChildAssetType(AssetType childAssetType) {
        this.childAssetType = childAssetType;
    }

    public AssetType getParentAssetType() {
        return parentAssetType;
    }

    public void setParentAssetType(AssetType parentAssetType) {
        this.parentAssetType = parentAssetType;
    }
}

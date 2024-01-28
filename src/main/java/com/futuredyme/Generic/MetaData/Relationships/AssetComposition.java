package com.futuredyme.Generic.MetaData.Relationships;

import com.futuredyme.Generic.Data.Resources.Asset;
import jakarta.persistence.*;

@Entity
public class AssetComposition {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "parent_asset_id", nullable = false)
    private Asset parentAsset;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "child_asset_id", nullable = false)
    private Asset childAsset;

    public Asset getChildAsset() {
        return childAsset;
    }

    public void setChildAsset(Asset childAsset) {
        this.childAsset = childAsset;
    }

    public Asset getParentAsset() {
        return parentAsset;
    }

    public void setParentAsset(Asset parentAsset) {
        this.parentAsset = parentAsset;
    }


    public Long getId() {
        return id;
    }
}

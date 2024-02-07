package com.futuredyme.Generic.Data.Physical;

import com.futuredyme.Generic.MetaData.Relationships.Closure;
import jakarta.persistence.*;

import java.util.List;

/**
 * Allows Assets to be part of a single tree only.
 * */
@Entity
@Table(name = "asset_closure", uniqueConstraints = {
        @UniqueConstraint(name = "uc_asset_closure", columnNames = {"asset_child_id", "depth"})
})
public class AssetClosure implements Closure<Asset, AssetClosure> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset assetParent;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "asset_child_id", nullable = false)
    private Asset assetChild;
    @Column(name = "depth", nullable = false)
    private Integer depth;

    protected AssetClosure() {
    }

    protected AssetClosure(Asset assetParent, Asset assetChild, Integer depth) {
        this.assetParent = assetParent;
        this.assetChild = assetChild;
        this.depth = depth;
    }

    @Override
    public Asset getChild() {
        return assetChild;
    }

    @Override
    public void setChild(Asset assetChild) {
        this.assetChild = assetChild;
    }

    @Override
    public Integer getDepth() {
        return depth;
    }

    @Override
    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    @Override
    public Asset getParent() {
        return assetParent;
    }

    @Override
    public void setParent(Asset assetParent) {
        this.assetParent = assetParent;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public List<Asset> getNodes() {
        return List.of(assetParent, assetChild);
    }
}
package com.futuredyme.Data.Generic.Physical.Asset;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureGraph;
import jakarta.persistence.*;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Allows Assets to be part of a single tree only.
 * */
@Entity
@Table(name = "asset_closure", uniqueConstraints = {
        @UniqueConstraint(name = "uc_asset_closure", columnNames = {"child_id", "depth"})
})
public class AssetClosure implements Closure<Asset, AssetClosure> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private Asset parent;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private Asset child;
    @Column(name = "depth", nullable = false)
    private Integer depth;

    protected AssetClosure() {
    }

    protected AssetClosure(Asset parent, Asset child, Integer depth) {
        this.parent = parent;
        this.child = child;
        this.depth = depth;
    }

    @Override
    public Asset getChild() {
        return child;
    }

    @Override
    public void setChild(Asset assetChild) {
        this.child = assetChild;
    }

    @Override
    public Integer getDepth() {
        return depth;
    }

    @Override
    public Float getWeighting() {
        return 1F;
    }

    @Override
    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    @Override
    public Asset getParent() {
        return parent;
    }

    @Override
    public void setParent(Asset assetParent) {
        this.parent = assetParent;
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
        return List.of(parent, child);
    }


}
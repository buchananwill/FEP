package com.futuredyme.Data.Generic.Physical.Asset;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.List;

/**
 * Allows Assets to be part of a single tree only.
 * */
@Entity
@Table(name = "asset_closure", uniqueConstraints = {
        @UniqueConstraint(name = "uc_asset_closure", columnNames = {"child_id", "depth"})
})
@Audited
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
    private Integer depth = 0;
    @Column(name = "weighting", nullable = false)
    private Float weighting = 1F;

    protected AssetClosure() {
    }

    public AssetClosure(Asset parent, Asset child) {
        this.parent = parent;
        this.child = child;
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
    public void setChild(Asset child) {
        this.child = child;
    }

    @Override
    public Integer getDepth() {
        return depth;
    }

    @Override
    public Float getWeighting() {
        return this.weighting;
    }

    @Override
    public void setWeighting(Float weighting) {
        this.weighting = weighting;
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
    public void setParent(Asset parent) {
        this.parent = parent;
    }

    @Override
    public List<Asset> getNodes() {
        return List.of(parent, child);
    }

    @Override
    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }


}
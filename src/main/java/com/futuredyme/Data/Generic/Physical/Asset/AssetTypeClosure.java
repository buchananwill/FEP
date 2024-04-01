package com.futuredyme.Data.Generic.Physical.Asset;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "asset_type_closure")
@Audited
public class AssetTypeClosure implements Closure<AssetType, AssetTypeClosure> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private AssetType parent;

    @ManyToOne(optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private AssetType child;

    @Column(name = "depth", nullable = false)
    private Integer depth;

    @Column(name = "weighting", nullable = false)
    private Float weighting = 1F;

    public AssetTypeClosure(AssetType parent, AssetType child, Integer depth) {
        this.parent = parent;
        this.child = child;
        this.depth = depth;
    }

    public AssetTypeClosure() {
    }

    public AssetTypeClosure(AssetType parent, AssetType child) {
        this.parent = parent;
        this.child = child;
    }

    public Float getWeighting() {
        return weighting;
    }

    public void setWeighting(Float weighting) {
        this.weighting = weighting;
    }

    public Integer getDepth() {
        return depth;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public AssetType getChild() {
        return child;
    }

    public void setChild(AssetType child) {
        this.child = child;
    }

    public AssetType getParent() {
        return parent;
    }

    public void setParent(AssetType parent) {
        this.parent = parent;
    }

    @Override
    public List<AssetType> getNodes() {
        return List.of(parent, child);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetTypeClosure that)) return false;
        if (id != null && that.getId() != null)
            return Objects.equals(id, that.getId());
        else return Objects.equals(parent, that.getParent()) && Objects.equals(child, that.getChild());
    }

    @Override
    public int hashCode() {
        return Objects.hash(parent, child);
    }
}
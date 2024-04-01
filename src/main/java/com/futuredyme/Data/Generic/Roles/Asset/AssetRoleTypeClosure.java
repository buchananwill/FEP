package com.futuredyme.Data.Generic.Roles.Asset;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "asset_role_type_closure", uniqueConstraints = {
        @UniqueConstraint(name = "uc_assetroletypeclosure", columnNames = {"parent_id", "child_id"})
})
@Audited
public class AssetRoleTypeClosure implements Closure<AssetRoleType, AssetRoleTypeClosure> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private AssetRoleType parent;
    @Column(name = "depth", nullable = false)
    private Integer depth;
    @Column(name = "weighting", nullable = false)
    private Float weighting = 1F;
    @ManyToOne(optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private AssetRoleType child;

    public AssetRoleTypeClosure() {
    }

    public AssetRoleTypeClosure(AssetRoleType parent, AssetRoleType child, Integer depth) {
        this.parent = parent;
        this.depth = depth;
        this.child = child;
    }

    public AssetRoleTypeClosure(AssetRoleType parent, AssetRoleType child) {
        this.parent = parent;
        this.child = child;
    }

    @Override
    public int hashCode() {
        return Objects.hash(parent, child);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetRoleTypeClosure that)) return false;
        if (this.id != null && that.getId() != null) return Objects.equals(id, that.getId()) ;
        else return Objects.equals(parent, that.getParent()) && Objects.equals(child, that.getChild());
    }

    @Override
    public Long getId() {
        return id;
    }

    public AssetRoleType getChild() {
        return child;
    }

    @Override
    public void setChild(AssetRoleType child) {
        this.child = child;
    }

    @Override
    public Integer getDepth() {
        return depth;
    }

    @Override
    public Float getWeighting() {
        return weighting;
    }

    public void setWeighting(Float weighting) {
        this.weighting = weighting;
    }

    @Override
    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    @Override
    public AssetRoleType getParent() {
        return parent;
    }

    @Override
    public void setParent(AssetRoleType parent) {
        this.parent = parent;
    }

    @Override
    public List<AssetRoleType> getNodes() {
        return List.of(parent, child);
    }

    public void setId(Long id) {
        this.id = id;
    }
}
package com.futuredyme.Data.Generic.Physical.Product.Component;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "product_component_state_dependency")
public class ProductComponentStateDependency implements Closure<ProductComponentState, ProductComponentStateDependency> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "depth", nullable = false)
    private Integer depth;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private ProductComponentState child;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private ProductComponentState parent;

    @Column(name = "weighting", nullable = false)
    private Float weighting = 1F;

    public ProductComponentStateDependency(ProductComponentState parent, ProductComponentState child, Integer depth) {
        this.depth = depth;
        this.child = child;
        this.parent = parent;
    }

    protected ProductComponentStateDependency() {
    }

    @Override
    public Float getWeighting() {
        return weighting;
    }

    public void setWeighting(Float weighting) {
        this.weighting = weighting;
    }


    @Override
    public List<ProductComponentState> getNodes() {
        return null;
    }

    public ProductComponentState getParent() {
        return parent;
    }

    public void setParent(ProductComponentState parent) {
        this.parent = parent;
    }

    public ProductComponentState getChild() {
        return child;
    }

    public void setChild(ProductComponentState child) {
        this.child = child;
    }

    public Integer getDepth() {
        return depth;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}
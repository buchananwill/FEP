package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;

/**
 * <strong>ProductClosure</strong> maps the development of one product from another.
 * */
@Entity
@Table(name = "product_closure", uniqueConstraints = {
        @UniqueConstraint(name = "uc_product_closure_parent_id", columnNames = {"parent_id", "child_id"})
})
public class ProductClosure implements Closure<Product, ProductClosure> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private Product parent;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private Product child;

    @Column(name = "depth", nullable = false)
    private Integer depth;

    @Column(name = "weighting")
    private Float weighting = 0F;

    public ProductClosure(Product parent, Product child) {
        this.parent = parent;
        this.child = child;
    }

    @Override
    public Float getWeighting() {
        return weighting;
    }

    public void setWeighting(Float weighting) {
        this.weighting = weighting;
    }

    protected ProductClosure() {
    }

    public ProductClosure(@NotNull Product parent,@NotNull Product child, Integer depth) {
        this.parent = parent;
        this.child = child;
        this.depth = depth;
    }

    public Integer getDepth() {
        return depth;
    }



    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public Product getChild() {
        return child;
    }

    public void setChild(Product child) {
        this.child = child;
    }

    public Product getParent() {
        return parent;
    }

    public void setParent(Product parent) {
        this.parent = parent;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public List<Product> getNodes() {
        return List.of(parent, child);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductClosure that)) return false;
        if (id != null && that.getId() != null) return Objects.equals(id, that.getId());
        return Objects.equals(parent, that.getParent()) && Objects.equals(child, that.getChild());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, parent, child);
    }
}
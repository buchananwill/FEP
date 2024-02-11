package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureGraph;
import jakarta.persistence.*;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * <strong>ProductClosure</strong> maps the development of one product from another.
 * */
@Entity
@Table(name = "product_closure", uniqueConstraints = {
        @UniqueConstraint(name = "uc_product_closure_child_id", columnNames = {"child_id", "depth"}),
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

    public ProductClosure() {
    }

    public ProductClosure(Product parent, Product child, Integer depth) {
        this.parent = parent;
        this.child = child;
        this.depth = depth;
    }

    public Integer getDepth() {
        return depth;
    }

    @Override
    public Float getWeighting() {
        return 1F;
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



}
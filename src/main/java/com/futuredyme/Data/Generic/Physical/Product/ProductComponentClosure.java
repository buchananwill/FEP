package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "product_component_closure")
public class ProductComponentClosure implements Closure<ProductComponent, ProductComponentClosure>, LongIdentifiable {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private ProductComponent parent;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private ProductComponent child;

    @Column(name = "depth", nullable = false)
    private Integer depth;


    public ProductComponentClosure() {
    }

    public ProductComponentClosure(ProductComponent parent, ProductComponent child, Integer depth) {
        this.parent = parent;
        this.depth = depth;
        this.child = child;
    }

    public ProductComponent getChild() {
        return child;
    }

    public void setChild(ProductComponent child) {
        this.child = child;
    }

    public Integer getDepth() {
        return depth;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public ProductComponent getParent() {
        return parent;
    }

    public void setParent(ProductComponent parent) {
        this.parent = parent;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public List<ProductComponent> getNodes() {
        return List.of(parent, child);
    }

}
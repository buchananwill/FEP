package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import jakarta.persistence.*;

import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "product_component_closure", uniqueConstraints = {
        @UniqueConstraint(name = "uc_product_component_closure", columnNames = {"parent_id", "child_id"})
})

public class ProductComponentAttachment implements Closure<ProductComponent, ProductComponentAttachment>, LongIdentifiable {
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

    @Column(name = "attaches")
    private Boolean directAttachment;

    public Boolean getDirectAttachment() {
        return directAttachment;
    }

    public void setDirectAttachment(Boolean directAttachment) {
        this.directAttachment = directAttachment;
    }

    protected ProductComponentAttachment() {
    }

    public ProductComponentAttachment(ProductComponent parent, ProductComponent child, Integer depth) {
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
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductComponentAttachment that)) return false;
        if (id != null && that.getId() != null) return id.equals(that.getId());
        return Objects.equals(parent, that.getParent()) && Objects.equals(child, that.getChild());
    }

    // TODO could this be computed and cached with a lifecycle callback?
    @Override
    public int hashCode() {
        return Objects.hash(parent, child);
    }

    @Override
    public List<ProductComponent> getNodes() {
        return List.of(parent, child);
    }

}
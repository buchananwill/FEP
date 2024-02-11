package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import jakarta.persistence.*;

import java.util.List;


@Entity
@Table(name = "product_component_attachent_dependency", uniqueConstraints = {
        @UniqueConstraint(name = "uc_product_component_attachment_dependency", columnNames = {"parent_id", "child_id"})
})
public class ProductComponentAttachmentDependency implements Closure<ProductComponentAttachment, ProductComponentAttachmentDependency> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private ProductComponentAttachment parent;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private ProductComponentAttachment child;

    @Column(name = "depth", nullable = false)
    private Integer depth;

    @Override
    public List<ProductComponentAttachment> getNodes() {
        return List.of(parent, child);
    }

    public ProductComponentAttachmentDependency() {
    }

    public ProductComponentAttachmentDependency(ProductComponentAttachment parent, ProductComponentAttachment child, Integer depth) {
        this.parent = parent;
        this.child = child;
        this.depth = depth;
    }

    public ProductComponentAttachment getChild() {
        return child;
    }

    public void setChild(ProductComponentAttachment child) {
        this.child = child;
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

    public ProductComponentAttachment getParent() {
        return parent;
    }

    public void setParent(ProductComponentAttachment parent) {
        this.parent = parent;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}
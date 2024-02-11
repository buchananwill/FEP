package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.MetaData.Relationships.Closure;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.Data.Generic.Physical.AttachmentProperties;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "product_component_closure", uniqueConstraints = {
        @UniqueConstraint(name = "uc_product_component_attachment", columnNames = {"parent_id", "child_id"})
})

public class ProductComponentAttachment implements Closure<ProductComponent, ProductComponentAttachment>, ClosureNode<ProductComponentAttachment, ProductComponentAttachmentDependency>, LongIdentifiable {

    @Transient
    private final ClosureManager<ProductComponentAttachment, ProductComponentAttachmentDependency> closureManager;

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

    @Embedded
    private AttachmentProperties attachmentProperties = new AttachmentProperties();

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ProductComponentAttachmentDependency> closuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ProductComponentAttachmentDependency> closuresAsChild = new ArrayList<>();

    public AttachmentProperties getAttachmentProperties() {
        return attachmentProperties;
    }

    public void setAttachment(AttachmentProperties attachmentTimes) {
        this.attachmentProperties = attachmentTimes;
    }

    protected ProductComponentAttachment() {
        this.closureManager = new ClosureManager<>(this);
    }

    public ProductComponentAttachment(ProductComponent parent, ProductComponent child, Integer depth) {
        this.parent = parent;
        this.depth = depth;
        this.child = child;
        this.closureManager = new ClosureManager<>(this);
        closureManager.addRecursiveRelationship();

    }

    @Override
    public List<ProductComponentAttachmentDependency> getAllClosures() {
        return closureManager.getAllClosures();
    }

    @Override
    public ProductComponentAttachmentDependency attachToClosure(ProductComponentAttachment parent, int depth) {
        return new ProductComponentAttachmentDependency(parent, this, depth);
    }

    @Override
    public void addClosure(ProductComponentAttachmentDependency closure) {
        closureManager.addClosure(closure);
    }

    @Override
    public void attachToParent(ProductComponentAttachment parent) {
        closureManager.attachParent(parent);
    }

    @Override
    public Float getWeighting() {
        return attachmentProperties.getWeighting();
    }

    @Override
    public List<ProductComponentAttachmentDependency> detachFromParents() {
        return closureManager.detachParents();
    }

    @Override
    public Set<ProductComponentAttachment> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public List<ProductComponentAttachmentDependency> getClosuresAsParent() {
        return closuresAsParent;
    }

    public List<ProductComponentAttachmentDependency> getClosuresAsChild() {
        return closuresAsChild;
    }


    // TODO could this be computed and cached with a lifecycle callback?
    @Override
    public int hashCode() {
        return Objects.hash(parent, child);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductComponentAttachment that)) return false;
        if (id != null && that.getId() != null) return id.equals(that.getId());
        return Objects.equals(parent, that.getParent()) && Objects.equals(child, that.getChild());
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



    @Override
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
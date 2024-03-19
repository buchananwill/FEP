package com.futuredyme.Data.Generic.Physical.Product.Component;

import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.Data.Generic.Physical.Product.Product;
import com.futuredyme.Data.Generic.Physical.State.Transformation;
import com.futuredyme.Data.Generic.Physical.State.ReferencedState;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "product_component_state")
public class ProductComponentState implements ReferencedState<ProductComponent>, ClosureNode<ProductComponentState, ProductComponentStateDependency> {

    @Transient
    private final ClosureManager<ProductComponentState, ProductComponentStateDependency> closureManager;
    @Column(name = "description")
    private String description;
    @Embedded
    private Transformation transformation = new Transformation();
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "product_component_id", nullable = false)
    private ProductComponent entity;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "reference_id", nullable = false)
    private ProductComponent reference;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ProductComponentStateDependency> closuresAsChild = new ArrayList<>();
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ProductComponentStateDependency> closuresAsParent = new ArrayList<>();

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public ProductComponentState() {
        closureManager = new ClosureManager<>(this);
    }

    public ProductComponentState(Transformation transformation, ProductComponent entity, ProductComponent reference, String description) {
        this.transformation = transformation;
        this.entity = entity;
        this.reference = reference;
        closureManager = new ClosureManager<>(this);
        closureManager.addRecursiveRelationship();
        this.description = description;
        this.product = entity.getProduct();
    }



    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<ProductComponentStateDependency> getClosuresAsParent() {
        return closuresAsParent;
    }

    public void setClosuresAsParent(List<ProductComponentStateDependency> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
    }

    public List<ProductComponentStateDependency> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public List<ProductComponentStateDependency> getAllClosures() {
        return closureManager.getAllClosures();
    }

    @Override
    public ProductComponentStateDependency attachToClosure(ProductComponentState parent, int depth) {
        return new ProductComponentStateDependency(parent, this, depth);
    }

    @Override
    public void addClosure(ProductComponentStateDependency closure) {
        closureManager.addClosure(closure);
    }

    @Override
    public void attachToParent(ProductComponentState parent) {
        closureManager.attachParent(parent);
    }

    @Override
    public List<ProductComponentStateDependency> detachFromParents() {
        return closureManager.detachParents();
    }

    @Override
    public Set<ProductComponentState> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public void setClosuresAsChild(List<ProductComponentStateDependency> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    public ProductComponent getReference() {
        return reference;
    }

    public void setReference(ProductComponent reference) {
        this.reference = reference;
    }

    public ProductComponent getEntity() {
        return entity;
    }

    @Override
    public Transformation getState() {
        return transformation;
    }

    @Override
    public void setState(Transformation transformation) {
        this.transformation = transformation;
    }

    public void setEntity(ProductComponent entity) {
        this.entity = entity;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}
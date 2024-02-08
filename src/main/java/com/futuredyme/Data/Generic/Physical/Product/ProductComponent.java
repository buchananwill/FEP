package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.Data.Generic.Physical.Component.Component;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "product_component")
public class ProductComponent implements ClosureNode<ProductComponent, ProductComponentClosure>, LongIdentifiable {


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "component_id", nullable = false)
    private Component component;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ProductComponentClosure> closuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ProductComponentClosure> closuresAsChild = new ArrayList<>();

    @Transient
    private final ClosureManager<ProductComponent, ProductComponentClosure> closureManager = new ClosureManager<>(this);

    protected ProductComponent() {
    }

    public ProductComponent(Product product, Component component) {
        this.product = product;
        this.component = component;
    }

    @Override
    public List<ProductComponentClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    @Override
    public List<ProductComponentClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public List<ProductComponentClosure> getAllClosures() {
        return closureManager.getAllClosures();
    }

    @Override
    public ProductComponentClosure attachToClosure(ProductComponent parent, int depth) {
        return new ProductComponentClosure(parent,  this, depth);
    }

    @Override
    public void addClosure(ProductComponentClosure closure) {
        closureManager.addClosure(closure);
    }

    @Override
    public String toString() {
        return "ProductComponent{" +
                "product=" + product.getName() +
                ", component=" + component.getName() +
                '}';
    }

    // Todo: Does this method need to return the closure?
    @Override
    public void attachToParent(ProductComponent parent) {
        closureManager.attachParent(parent);
    }

    @Override
    public List<ProductComponentClosure> detachFromParents() {
        return closureManager.detachParents();
    }

    @Override
    public Set<ProductComponent> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public Component getComponent() {
        return component;
    }

    public void setComponent(Component component) {
        this.component = component;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}
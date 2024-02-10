package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManagerWithGraph;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNodeWithGraph;
import com.futuredyme.Data.Generic.Physical.Attachment;
import com.futuredyme.Data.Generic.Physical.Component.Component;
import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "product_component")
public class ProductComponent implements ClosureNodeWithGraph<ProductComponent, ProductComponentClosure, ProductComponentGraph>, LongIdentifiable {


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

    @OneToOne(cascade = {CascadeType.MERGE, CascadeType.REMOVE}, orphanRemoval = true)
    @JoinColumn(name = "root_graph_id")
    private ProductComponentGraph rootGraph;

    @Embedded
    private Attachment attachment = new Attachment();

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ProductComponentClosure> closuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ProductComponentClosure> closuresAsChild = new ArrayList<>();

    @Transient
    private final ClosureManagerWithGraph<ProductComponent, ProductComponentClosure, ProductComponentGraph> closureManager;

    public Attachment getAttachment() {
        return attachment;
    }

    public void setAttachment(Attachment attachment) {
        this.attachment = attachment;
    }

    public void setRootGraph(ProductComponentGraph rootGraph) {
        this.rootGraph = rootGraph;
    }

    protected ProductComponent() {
        closureManager = new ClosureManagerWithGraph<>(this);
    }

    public ProductComponent(Product product, Component component) {
        this.product = product;
        this.component = component;
        product.getProductComponents().add(this);
        component.getProductComponents().add(this);
        ProductComponentGraph attachmentGraph = product.getAttachmentGraph();
        this.closureManager = new ClosureManagerWithGraph<>(this, attachmentGraph);
        this.closureManager.addRecursiveRelationship();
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
    public ProductComponentGraph getRootGraph() {
        return this.rootGraph != null ? this.rootGraph
                : this.product != null ? getProduct().getAttachmentGraph()
                : null;
    }

    @Override
    public ProductComponentClosure attachToClosure(ProductComponent parent, Integer depth, ProductComponentGraph graph) {
        return new ProductComponentClosure(parent, this, depth, graph);
    }

    @Override
    public List<ProductComponentClosure> getClosuresAsChild(ProductComponentGraph graph) {
        return closureManager.filterClosuresForGraph(getClosuresAsChild(), graph);
    }

    @Override
    public List<ProductComponentClosure> getAllClosures(ProductComponentGraph graph) {
        return closureManager.getAllClosures(graph);
    }

    @Override
    public List<ProductComponentClosure> getClosuresAsParent(ProductComponentGraph graph) {
        return closureManager.filterClosuresForGraph(getClosuresAsParent(), graph);
    }

    @Override
    public Set<ProductComponent> getAllNodes(ProductComponentGraph graph) {
        return closureManager.getAllNodes(graph);
    }

    @Override
    public void attachToParent(ProductComponent parent, ProductComponentGraph graph) {
        closureManager.attachParent(parent, graph);
    }

    @Override
    public List<ProductComponentClosure> getAllClosures() {
        return closureManager.getAllClosures();
    }

    @Override
    public ProductComponentClosure attachToClosure(ProductComponent parent, int depth) {
        return new ProductComponentClosure(parent,  this, depth, getRootGraph());
    }

    @Override
    public void addClosure(ProductComponentClosure closure) {
        closureManager.addClosure(closure);
    }

    @Override
    public String toString() {
        Optional<Product> optionalProduct = Optional.ofNullable(product);
        Optional<Component> optionalComponent = Optional.ofNullable(component);


        return "ProductComponent{" +
                "product=" + optionalProduct.map(Product::getName).orElse("{no product name}") +
                ", component=" + optionalComponent.map(Component::getName).orElse("{no component name}") +
                '}';
    }

    // Todo: Does this method need to return the closure?
    @Override
    public void attachToParent(ProductComponent parent) {
        closureManager.attachParent(parent, getRootGraph());
    }

    @Override
    public List<ProductComponentClosure> detachFromParents() {
        return closureManager.detachParents();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductComponent that)) return false;
        if (id != null && that.getId() != null) return id.equals(that.getId());
        return Objects.equals(product, that.getProduct()) && Objects.equals(component, that.getComponent());
    }

    @Override
    public int hashCode() {
        return Objects.hash(product, component);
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
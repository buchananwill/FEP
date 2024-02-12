package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.Data.Generic.Physical.Component.Component;
import com.futuredyme.Data.Generic.Physical.Product.Transformations.ProductTransformation;
import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "product_component", uniqueConstraints = {
        @UniqueConstraint(name = "uc_productcomponent_name", columnNames = {"name", "product_id", "component_id"})
})

public class ProductComponent implements ClosureNode<ProductComponent, ProductComponentAttachment>, LongIdentifiable {


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", unique = true, length = 36)
    private String name;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "component_id", nullable = false)
    private Component component;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ProductComponentAttachment> closuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ProductComponentAttachment> closuresAsChild = new ArrayList<>();

    @Transient
    private final ClosureManager<ProductComponent, ProductComponentAttachment> closureManager;

    @OneToMany(mappedBy = "productComponent", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductTransformation> productTransformations = new LinkedHashSet<>();

    public Set<ProductTransformation> getProductTransformations() {
        return productTransformations;
    }

    public void setProductTransformations(Set<ProductTransformation> productTransformations) {
        this.productTransformations = productTransformations;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    protected ProductComponent() {
        closureManager = new ClosureManager<>(this);
    }

    public ProductComponent(Product product, Component component) {
        this.product = product;
        this.component = component;
        product.getProductComponents().add(this);
        component.getProductComponents().add(this);
        this.closureManager = new ClosureManager<>(this);
        this.closureManager.addRecursiveRelationship();
    }

    @Override
    public List<ProductComponentAttachment> getClosuresAsParent() {
        return closuresAsParent;
    }

    @Override
    public List<ProductComponentAttachment> getClosuresAsChild() {
        return closuresAsChild;
    }




    @Override
    public List<ProductComponentAttachment> getAllClosures() {
        return closureManager.getAllClosures();
    }

    @Override
    public ProductComponentAttachment attachToClosure(ProductComponent parent, int depth) {
        return new ProductComponentAttachment(parent,  this, depth);
    }

    @Override
    public void addClosure(ProductComponentAttachment closure) {
        closureManager.addClosure(closure);
    }

    @Override
    public String toString() {
        Optional<Product> optionalProduct = Optional.ofNullable(product);
        Optional<Component> optionalComponent = Optional.ofNullable(component);
        Optional<String> optionalName = Optional.ofNullable(name);

        return "ProductComponent{" +
                "product=" + optionalProduct.map(Product::getName).orElse("{no product name}") +
                ", component=" + optionalComponent.map(Component::getName).orElse("{no component name}") +
                ", name={" + optionalName.orElse("") + "}" +
                '}';
    }


    @Override
    public void attachToParent(ProductComponent parent) {
        closureManager.attachParent(parent);
    }

    @Override
    public List<ProductComponentAttachment> detachFromParents() {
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
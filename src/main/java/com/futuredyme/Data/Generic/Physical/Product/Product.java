package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.Interfaces.Nameable;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.Data.Generic.MetaData.Relationships.GraphType;
import com.futuredyme.Data.Generic.Physical.Asset.Asset;
import com.futuredyme.Data.Generic.Physical.PhysicalAttributes;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * Product is a consumer-facing, fungible item.
 * */
@Entity
@Table(name = "product")
public class Product implements ClosureNode<Product, ProductClosure>, Nameable {


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "quantity_in_stock", nullable = false)
    private Integer quantityInStock = 0;

    @Column(name = "product_code", unique = true, length = 36)
    private String productCode;

    @Column(name = "name", unique = true, length = 36)
    private String name;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "attachment_graph_id", unique = true)
    private ProductComponentGraph attachmentGraph;

    @Embedded
    private PhysicalAttributes physicalAttributes = new PhysicalAttributes();

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "product_type_id")
    private ProductType productType;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductClosure> closuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductClosure> closuresAsChild = new ArrayList<>();

    @Transient
    private final ClosureManager<Product, ProductClosure> closureManager = new ClosureManager<>(this);

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductComponent> productComponents = new LinkedHashSet<>();

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL)
    private List<ProductComponentGraph> productComponentGraphs = new ArrayList<>();

    @OneToMany(mappedBy = "productArchetype")
    private Set<Asset> registeredAssets = new LinkedHashSet<>();

    public Set<Asset> getRegisteredAssets() {
        return registeredAssets;
    }

    public void setRegisteredAssets(Set<Asset> registeredAssets) {
        this.registeredAssets = registeredAssets;
    }

    @NotNull
    public ProductComponentGraph getAttachmentGraph() {
        return attachmentGraph;
    }

    public void setAttachmentGraph(ProductComponentGraph attachmentGraph) {
        this.attachmentGraph = attachmentGraph;
    }

    public List<ProductComponentGraph> getProductComponentGraphs() {
        return productComponentGraphs;
    }

    public void setProductComponentGraphs(List<ProductComponentGraph> productComponentGraphs) {
        this.productComponentGraphs = productComponentGraphs;
    }

    protected Product() {
    }

    public Product(String name, ProductType productType, GraphType attachmentGraph) {
        this.name = name;
        this.productType = productType;
        this.attachmentGraph = new ProductComponentGraph(attachmentGraph, this);
    }

    public PhysicalAttributes getPhysicalAttributes() {
        return physicalAttributes;
    }

    public void setPhysicalAttributes(PhysicalAttributes physicalAttributes) {
        this.physicalAttributes = physicalAttributes;
    }

    public Set<ProductComponent> getProductComponents() {
        return productComponents;
    }

    public void setProductComponents(Set<ProductComponent> productComponents) {
        this.productComponents = productComponents;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public List<ProductClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    @Override
    public List<ProductClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    public void setClosuresAsChild(List<ProductClosure> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    @Override
    public List<ProductClosure> getAllClosures() {
        return null;
    }

    @Override
    public ProductClosure attachToClosure(Product parent, int depth) {
        return new ProductClosure(parent, this, depth);
    }

    @Override
    public void addClosure(ProductClosure closure) {
        closureManager.addClosure(closure);
    }

    @Override
    public void attachToParent(Product parent) {
        closureManager.attachParent(parent);
    }

    @Override
    public List<ProductClosure> detachFromParents() {
        return closureManager.detachParents();
    }

    @Override
    public Set<Product> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public void setClosuresAsParent(List<ProductClosure> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
    }

    public ProductType getProductType() {
        return productType;
    }

    public void setProductType(ProductType productType) {
        this.productType = productType;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public Integer getQuantityInStock() {
        return quantityInStock;
    }

    public void setQuantityInStock(Integer quantityInStock) {
        this.quantityInStock = quantityInStock;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @PrePersist
    public void prePersist() {

    }
}
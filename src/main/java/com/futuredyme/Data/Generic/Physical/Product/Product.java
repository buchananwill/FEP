package com.futuredyme.Data.Generic.Physical.Product;

import com.futuredyme.Data.Generic.Interfaces.Nameable;
import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.Data.Generic.Physical.Asset.Asset;
import com.futuredyme.Data.Generic.Physical.Product.Component.ProductComponent;
import com.futuredyme.Data.Generic.Physical.Product.Component.ProductComponentState;
import com.futuredyme.Data.Generic.Physical.State.Vector;
import com.futuredyme.ServiceLayers.Dto.Workshop.ProductDto;
import jakarta.persistence.*;

import java.util.*;

/**
 * Product is a consumer-facing, fungible item.
 * */
@Entity
@Table(name = "product")
public class Product implements ClosureNode<Product, ProductClosure>, Nameable, SelfSerializing<Product, ProductDto> {


    @Transient
    private final ClosureManager<Product, ProductClosure> closureManager = new ClosureManager<>(this);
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
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name="deltaX", column=@Column(name="sizeX")),
            @AttributeOverride(name="deltaY", column=@Column(name="sizeY")),
            @AttributeOverride(name="deltaZ", column=@Column(name="sizeZ"))
    })
    private Vector physicalAttributes = new Vector();
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "product_type_id")
    private ProductType productType;
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductClosure> closuresAsChild = new ArrayList<>();
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductComponent> productComponents = new LinkedHashSet<>();
    @OneToMany(mappedBy = "productArchetype")
    private Set<Asset> registeredAssets = new LinkedHashSet<>();

    @Column(name = "weight")
    private Double weight;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductComponentState> productComponentStates = new LinkedHashSet<>();

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public Set<ProductComponentState> getProductComponentStates() {
        return productComponentStates;
    }

    public void setProductComponentStates(Set<ProductComponentState> productComponentStates) {
        this.productComponentStates = productComponentStates;
    }

    protected Product() {
    }
    public Product(String name, ProductType productType) {
        this.name = name;
        this.productType = productType;
        closureManager.addRecursiveRelationship();
    }

    public Double getLength() {
        return physicalAttributes.getDeltaX();
    }

    public void setLength(Double length) {
        physicalAttributes.setDeltaX(length);
    }

    public Double getHeight() {
        return physicalAttributes.getDeltaY();
    }

    public void setHeight(Double height) {
        physicalAttributes.setDeltaY(height);
    }

    public Double getDepth() {
        return physicalAttributes.getDeltaZ();
    }

    public void setDepth(Double depth) {
        physicalAttributes.setDeltaZ(depth);
    }

    public Set<Asset> getRegisteredAssets() {
        return registeredAssets;
    }

    public void setRegisteredAssets(Set<Asset> registeredAssets) {
        this.registeredAssets = registeredAssets;
    }

    public Vector getPhysicalAttributes() {
        return physicalAttributes;
    }

    public void setPhysicalAttributes(Vector physicalAttributes) {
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
        return closureManager.getAllClosures();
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


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product product)) return false;
        if (id != null && product.getId() != null) return Objects.equals(id, product.getId());
        if (productCode != null && product.getProductCode() != null) return
                Objects.equals(productCode, product.getProductCode());
        if (name != null &&  product.getName() != null) return Objects.equals(name, product.getName());
        return product.hashCode() == hashCode();
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, productCode, name);
    }

    @Override
    public ProductDto convertToDto() {
        return ProductDto.extract(this);
    }
}
package com.futuredyme.Data.Generic.Physical.Component;

import com.futuredyme.Data.Generic.Physical.Asset.AssetComponent;
import com.futuredyme.Data.Generic.Physical.PhysicalAttributes;
import com.futuredyme.Data.Generic.Physical.Product.ProductComponent;
import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A <strong>Component</strong> is a fungible items that are measured by discrete count. E.g. nuts and bolts. <br>
 * Individual instances do not have separate records, since they cannot be distinguished. <br>
 * Fungibility is the discriminator between an {@link com.futuredyme.Data.Generic.Physical.Asset.Asset} and a <strong>Component</strong>.
 * Components can be required for the assembly of multiple other components.
 * */
@Entity
@Table(name = "component")
public class Component {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "part_code", unique = true)
    private String partCode;

    @Column(name = "name", length = 36)
    private String name;

    @Column(name = "quantity_in_stock", nullable = false)
    private Long quantityInStock = 0L;

    @Column(name = "description")
    private String description;

    @ManyToOne
    @JoinColumn(name = "component_type_id")
    private ComponentType componentType;
    @Embedded
    private PhysicalAttributes physicalAttributes = new PhysicalAttributes();

    @OneToMany(mappedBy = "component", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProductComponent> productComponents = new LinkedHashSet<>();

    @OneToMany(mappedBy = "component", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AssetComponent> assetComponents = new LinkedHashSet<>();

    public Set<AssetComponent> getAssetComponents() {
        return assetComponents;
    }

    public void setAssetComponents(Set<AssetComponent> assetComponents) {
        this.assetComponents = assetComponents;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    protected Component() {
    }

    public Component(String name, ComponentType componentType) {
        this.name = name;
        this.componentType = componentType;
    }

    public Set<ProductComponent> getProductComponents() {
        return productComponents;
    }

    public void setProductComponents(Set<ProductComponent> productComponents) {
        this.productComponents = productComponents;
    }

    public String getPartCode() {
        return partCode;
    }

    public void setPartCode(String partCode) {
        this.partCode = partCode;
    }

    public ComponentType getComponentType() {
        return componentType;
    }

    public void setComponentType(ComponentType componentType) {
        this.componentType = componentType;
    }


    public Double getWeight() {
        return physicalAttributes.getWeight();
    }

    public void setWeight(Double weight) {
        this.physicalAttributes.setWeight(weight);
    }

    public Double getDepth() {
        return physicalAttributes.getDepth();
    }

    public void setDepth(Double depth) {
        this.physicalAttributes.setDepth(depth);
    }

    public Double getWidth() {
        return physicalAttributes.getWidth();
    }

    public void setWidth(Double width) {
        this.physicalAttributes.setWidth(width);
    }

    public Double getLength() {
        return physicalAttributes.getLength();
    }

    public void setLength(Double length) {
        this.physicalAttributes.setLength(length);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getQuantityInStock() {
        return quantityInStock;
    }

    public void setQuantityInStock(Long quantityInStock) {
        this.quantityInStock = quantityInStock;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}